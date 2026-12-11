package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Crop;
import com.agroquantumledger.entity.Farm;
import com.agroquantumledger.entity.Harvest;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:crop-repository;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class CropRepositoryTest {

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HarvestRepository harvestRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void findsOnlyFarmerOwnedCropsHarvestsAndProducts() {
        User farmer = saveFarmer("farmer@example.test");
        User otherFarmer = saveFarmer("other@example.test");
        Farm farm = farmRepository.saveAndFlush(Farm.builder()
                .farmer(farmer)
                .farmName("Rice Farm")
                .build());
        Farm otherFarm = farmRepository.saveAndFlush(Farm.builder()
                .farmer(otherFarmer)
                .farmName("Wheat Farm")
                .build());
        Crop rice = cropRepository.saveAndFlush(Crop.builder().farm(farm).cropName("Rice").build());
        Crop wheat = cropRepository.saveAndFlush(Crop.builder().farm(otherFarm).cropName("Wheat").build());
        Harvest riceHarvest = harvestRepository.saveAndFlush(
                Harvest.builder().crop(rice).batchNumber("RICE-BATCH").build());
        Harvest wheatHarvest = harvestRepository.saveAndFlush(
                Harvest.builder().crop(wheat).batchNumber("WHEAT-BATCH").build());
        productRepository.saveAndFlush(Product.builder()
                .productCode("RICE-PRODUCT")
                .harvest(riceHarvest)
                .build());
        productRepository.saveAndFlush(Product.builder()
                .productCode("WHEAT-PRODUCT")
                .harvest(wheatHarvest)
                .build());

        assertThat(cropRepository.findAllByFarmerId(farmer.getId()))
                .extracting(Crop::getCropName)
                .containsExactly("Rice");
        assertThat(harvestRepository.findAllByFarmerId(farmer.getId()))
                .extracting(harvest -> harvest.getCrop().getFarm().getFarmName())
                .containsExactly("Rice Farm");
        assertThat(productRepository.findAllByFarmerId(farmer.getId()))
                .extracting(Product::getProductCode)
                .containsExactly("RICE-PRODUCT");
    }

    private User saveFarmer(String email) {
        return userRepository.saveAndFlush(User.builder()
                .fullName("Test Farmer")
                .email(email)
                .mobileNumber("0000000000")
                .password("test")
                .role(Role.FARMER)
                .build());
    }
}
