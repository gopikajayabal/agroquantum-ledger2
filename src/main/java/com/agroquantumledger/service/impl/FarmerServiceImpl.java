package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.dto.CropDto;
import com.agroquantumledger.dto.FarmDto;
import com.agroquantumledger.dto.HarvestDto;
import com.agroquantumledger.entity.*;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.qr.QrCodeService;
import com.agroquantumledger.repository.*;
import com.agroquantumledger.service.FarmerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FarmerServiceImpl implements FarmerService {

    private static final Logger log = LoggerFactory.getLogger(FarmerServiceImpl.class);

    private final FarmRepository farmRepository;
    private final CropRepository cropRepository;
    private final HarvestRepository harvestRepository;
    private final ProductRepository productRepository;
    private final BlockchainService blockchainService;
    private final QrCodeService qrCodeService;
    private final ObjectMapper objectMapper;

    public FarmerServiceImpl(FarmRepository farmRepository, CropRepository cropRepository,
                              HarvestRepository harvestRepository, ProductRepository productRepository,
                              BlockchainService blockchainService, QrCodeService qrCodeService,
                              ObjectMapper objectMapper) {
        this.farmRepository = farmRepository;
        this.cropRepository = cropRepository;
        this.harvestRepository = harvestRepository;
        this.productRepository = productRepository;
        this.blockchainService = blockchainService;
        this.qrCodeService = qrCodeService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public Farm registerFarm(User farmer, FarmDto dto) {
        Farm farm = Farm.builder()
                .farmer(farmer)
                .farmName(dto.getFarmName())
                .farmLocation(dto.getFarmLocation())
                .state(dto.getState())
                .district(dto.getDistrict())
                .areaInAcres(dto.getAreaInAcres())
                .soilType(dto.getSoilType())
                .irrigationSource(dto.getIrrigationSource())
                .farmRegistrationNumber(dto.getFarmRegistrationNumber())
                .build();
        return farmRepository.save(farm);
    }

    @Override
    public List<Farm> myFarms(User farmer) {
        return farmRepository.findAllByFarmerId(farmer.getId());
    }

    @Override
    @Transactional
    public Crop registerCrop(User farmer, CropDto dto) {
        Farm farm = farmRepository.findById(dto.getFarmId())
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found"));
        if (!farm.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("You do not own this farm");
        }

        Crop crop = Crop.builder()
                .farm(farm)
                .cropName(dto.getCropName())
                .cropVariety(dto.getCropVariety())
                .seedType(dto.getSeedType())
                .seedSource(dto.getSeedSource())
                .sowingDate(dto.getSowingDate())
                .expectedHarvestDate(dto.getExpectedHarvestDate())
                .fertilizerDetails(dto.getFertilizerDetails())
                .pesticideDetails(dto.getPesticideDetails())
                .irrigationDetails(dto.getIrrigationDetails())
                .cultivationMethod(dto.getCultivationMethod())
                .build();
        return cropRepository.save(crop);
    }

    @Override
    public List<Crop> myCrops(User farmer) {
        return cropRepository.findAllByFarmerId(farmer.getId());
    }

    @Override
    @Transactional
    public Harvest recordHarvest(User farmer, HarvestDto dto) {
        Crop crop = cropRepository.findById(dto.getCropId())
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found"));
        if (!crop.getFarm().getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("You do not own this crop");
        }

        String batchNumber = "BATCH-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Harvest harvest = Harvest.builder()
                .crop(crop)
                .batchNumber(batchNumber)
                .harvestDate(dto.getHarvestDate())
                .quantityKg(dto.getQuantityKg())
                .qualityGrade(dto.getQualityGrade())
                .storageDetails(dto.getStorageDetails())
                .storageLocation(dto.getStorageLocation())
                .qualityCertificatePath(storeFile(dto.getQualityCertificate(), "certificates"))
                .harvestImagePath(storeFile(dto.getHarvestImage(), "harvest-images"))
                .build();
        Harvest savedHarvest = harvestRepository.save(harvest);

        String productCode = "PRD-" + batchNumber;
        Product product = Product.builder()
                .productCode(productCode)
                .harvest(savedHarvest)
                .currentStage(Product.ProductStage.HARVESTED)
                .currentHolderEmail(farmer.getEmail())
                .available(true)
                .build();

        String qrPath = qrCodeService.generateProductQr(productCode);
        product.setQrCodeImagePath(qrPath);
        Product savedProduct = productRepository.save(product);

        savedHarvest.setQrCodeImagePath(qrPath);
        harvestRepository.save(savedHarvest);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("cropName", crop.getCropName());
        payload.put("farmName", crop.getFarm().getFarmName());
        payload.put("quantityKg", dto.getQuantityKg());
        payload.put("qualityGrade", dto.getQualityGrade());
        payload.put("harvestDate", String.valueOf(dto.getHarvestDate()));

        String json = toJson(payload);

        blockchainService.submitTransaction(new TransactionRequest(
                farmer, productCode, batchNumber, "HARVEST_REGISTERED", json));

        log.info("Farmer {} registered harvest batch {} -> product {}", farmer.getEmail(), batchNumber, productCode);
        return savedHarvest;
    }

    @Override
    public List<Harvest> myHarvests(User farmer) {
        return harvestRepository.findAllByFarmerId(farmer.getId());
    }

    @Override
    public List<Product> myProducts(User farmer) {
        return productRepository.findAllByFarmerId(farmer.getId());
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize transaction payload", e);
        }
    }

    private String storeFile(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Path dir = Path.of("uploads/" + subDir + "/");
            Files.createDirectories(dir);
            String safeName = UUID.randomUUID() + "_" + StringUtils.cleanPath(file.getOriginalFilename());
            Path target = dir.resolve(safeName);
            file.transferTo(target);
            return target.toString();
        } catch (IOException e) {
            log.error("Failed to store uploaded file", e);
            return null;
        }
    }
}
