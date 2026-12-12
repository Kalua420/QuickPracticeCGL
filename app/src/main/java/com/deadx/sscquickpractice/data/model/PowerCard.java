package com.deadx.sscquickpractice.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "power_cards")
public class PowerCard {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int base;
    public long square;
    public long cube;
    public String trick;
}
