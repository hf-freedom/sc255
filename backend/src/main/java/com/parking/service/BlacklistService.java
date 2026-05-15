package com.parking.service;

import com.parking.model.Blacklist;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BlacklistService {
    @Autowired
    private ParkingStorage storage;

    public Blacklist addToBlacklist(String plateNumber, String reason, String operator) {
        Blacklist item = new Blacklist(plateNumber, reason);
        item.setId(storage.generateId());
        item.setOperator(operator);
        storage.getBlacklist().put(plateNumber, item);
        return item;
    }

    public void removeFromBlacklist(String plateNumber) {
        Blacklist item = storage.getBlacklist().get(plateNumber);
        if (item != null) {
            item.setActive(false);
        }
    }

    public List<Blacklist> getAllBlacklist() {
        return new ArrayList<>(storage.getBlacklist().values());
    }

    public Blacklist getBlacklistItem(String plateNumber) {
        return storage.getBlacklist().get(plateNumber);
    }
}
