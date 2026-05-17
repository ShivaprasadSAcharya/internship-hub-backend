package com.internshiphub.converter;

import com.internshiphub.enums.SkillLevel;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SkillLevelConverter implements AttributeConverter<SkillLevel, String> {
    @Override
    public String convertToDatabaseColumn(SkillLevel attribute) {
        return attribute == null ? null : attribute.name();
    }
    @Override
    public SkillLevel convertToEntityAttribute(String dbData) {
        return dbData == null ? null : SkillLevel.valueOf(dbData);
    }
}
