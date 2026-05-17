package com.internshiphub.converter;

import com.internshiphub.enums.InternshipRole;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;


    @Converter(autoApply = true)
    public class InternshipRoleConverter implements AttributeConverter<InternshipRole, String> {
        @Override
        public String convertToDatabaseColumn(InternshipRole attribute) {
            return attribute == null ? null : attribute.name();
        }
        @Override
        public InternshipRole convertToEntityAttribute(String dbData) {
            return dbData == null ? null : InternshipRole.valueOf(dbData);
        }
    }

