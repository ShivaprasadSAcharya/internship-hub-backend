package com.internshiphub.converter;

import com.internshiphub.enums.StudentStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class StudentStatusConverter implements AttributeConverter<StudentStatus, String> {
    @Override
    public String convertToDatabaseColumn(StudentStatus attribute) {
        return attribute == null ? null : attribute.name();
    }
    @Override
    public StudentStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : StudentStatus.valueOf(dbData);
    }
}