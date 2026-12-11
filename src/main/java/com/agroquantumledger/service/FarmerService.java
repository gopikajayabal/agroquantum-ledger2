package com.agroquantumledger.service;

import com.agroquantumledger.dto.CropDto;
import com.agroquantumledger.dto.FarmDto;
import com.agroquantumledger.dto.HarvestDto;
import com.agroquantumledger.entity.Crop;
import com.agroquantumledger.entity.Farm;
import com.agroquantumledger.entity.Harvest;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.User;

import java.util.List;

public interface FarmerService {

    Farm registerFarm(User farmer, FarmDto dto);

    List<Farm> myFarms(User farmer);

    Crop registerCrop(User farmer, CropDto dto);

    List<Crop> myCrops(User farmer);

    /** Records a harvest, generates the traceable Product + QR code, and appends a signed blockchain block. */
    Harvest recordHarvest(User farmer, HarvestDto dto);

    List<Harvest> myHarvests(User farmer);

    List<Product> myProducts(User farmer);
}
