package com.Thusia.RestAPI.Toolbox;
import com.Thusia.RestAPI.Entitys.CrmAccountAttributes;
import com.Thusia.RestAPI.Entitys.CrmModuleQueryResultItem;
import com.Thusia.RestAPI.Entitys.CrmUserAttributes;
import com.Thusia.RestAPI.Entitys.Relationships;
import com.google.gson.*;
import java.lang.reflect.Type;

// 1. The custom deserializer
public class CrmModuleQueryResultItemDeserializer implements JsonDeserializer<CrmModuleQueryResultItem> {
    @Override
    public CrmModuleQueryResultItem deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        // Read simple fields
        String type = jsonObject.get("type").getAsString();
        String id = jsonObject.has("id") ? jsonObject.get("id").getAsString() : null;

        // Get nested objects as JSON
        JsonObject attributesJson = jsonObject.getAsJsonObject("attributes");
        JsonObject relationshipsJson = jsonObject.has("relationships") ? jsonObject.getAsJsonObject("relationships") : null;

        // Create the result object
        CrmModuleQueryResultItem item = new CrmModuleQueryResultItem();
        item.type = type;
        item.id = id;

        // THE KEY PART: Choose class based on type field
        if ("Account".equals(type)) {
            item.attributes = context.deserialize(attributesJson, CrmAccountAttributes.class);
        } else if ("User".equals(type)) {
            item.attributes = context.deserialize(attributesJson, CrmUserAttributes.class);
        } else {
            throw new JsonParseException("Unknown type: " + type);
        }

        // Deserialize relationships
        if (relationshipsJson != null) {
            item.relationships = context.deserialize(relationshipsJson, Relationships.class);
        }

        return item;
    }
}