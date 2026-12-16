package com.digicelgroup.moncash.consomer;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class Model {
    public String toJSON() {
        return new GsonBuilder().setExclusionStrategies(new ExclusionStrategy() {
            public boolean shouldSkipField(FieldAttributes fieldAttributes) {
                return fieldAttributes.getName().equals("configurationMap");
            }

            public boolean shouldSkipClass(Class<?> aClass) {
                return false;
            }
        }).setPrettyPrinting().create().toJson(this);
    }

    @Override
    public String toString() {
        return toJSON();
    }
}
