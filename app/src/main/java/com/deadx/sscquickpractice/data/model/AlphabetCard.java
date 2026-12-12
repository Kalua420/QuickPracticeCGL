package com.deadx.sscquickpractice.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alphabet_cards")
public class AlphabetCard {

    @PrimaryKey
    @NonNull
    public String letter = "";

    public int forwardValue;
    public int reverseValue;

    @NonNull
    public String opposite = "";
}
