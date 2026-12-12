package com.deadx.sscquickpractice.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "fraction_cards")
public class FractionCard {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int numerator;
    public int denominator;
    public String decimalDisplay;
    public String percentageDisplay;
    public boolean repeating;
    public String hint;
}
