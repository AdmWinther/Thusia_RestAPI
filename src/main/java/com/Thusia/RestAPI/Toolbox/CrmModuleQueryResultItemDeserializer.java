package com.Thusia.RestAPI.Toolbox;
import com.Thusia.RestAPI.Entitys.CrmAttributeAccountReceive;
import com.Thusia.RestAPI.Entitys.CrmAttributeMailMaskReceive;
import com.Thusia.RestAPI.Entitys.CrmSendReceiveData;
import com.Thusia.RestAPI.Entitys.CrmRelationships;
import com.google.gson.*;
import java.lang.reflect.Type;

// 1. The custom deserializer
public class CrmModuleQueryResultItemDeserializer implements JsonDeserializer<CrmSendReceiveData> {
    @Override
    public CrmSendReceiveData deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        // Read simple fields
        String type = jsonObject.get("type").getAsString();
        String id = jsonObject.has("id") ? jsonObject.get("id").getAsString() : null;

        // Get nested objects as JSON
        JsonObject attributesJson = jsonObject.getAsJsonObject("attributes");
        JsonObject relationshipsJson = jsonObject.has("relationships") ? jsonObject.getAsJsonObject("relationships") : null;

        // Create the result object
        CrmSendReceiveData item = new CrmSendReceiveData();
        item.type = type;
        item.id = id;

        // THE KEY PART: Choose class based on type field
        if ("Account".equals(type)) {
            item.attributes = context.deserialize(attributesJson, CrmAttributeAccountReceive.class);
        } else if ("ADAM_Mask_Email_Module".equals(type)) {
            item.attributes = context.deserialize(attributesJson, CrmAttributeMailMaskReceive.class);
        } else {
            throw new JsonParseException("Unknown type: " + type);
        }

        // Deserialize relationships
        if (relationshipsJson != null) {
            item.crmRelationships = context.deserialize(relationshipsJson, CrmRelationships.class);
        }

        return item;
    }
}