package com.example.quickcash.utils.lib;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ObjectFilter<T> {
    public List<T> dynamicFilter(Map<String, Object> filters, List<T> objects) {
        List<T> filteredObject = new ArrayList<>();

        for (T object: objects) {
            boolean matches = true;

            for (Map.Entry<String, Object> entry : filters.entrySet()) {
                try {
                    Field field = object.getClass().getDeclaredField(entry.getKey());

                    Object value = field.get(object);

                    if (!Objects.equals(value, entry.getValue())) {
                        matches = false;
                        break;
                    }

                } catch (NoSuchFieldException | IllegalAccessException e) {
                    return filteredObject;
                }
            }

            if (matches) {
                filteredObject.add(object);
            }
        }

        return filteredObject;
    }
}
