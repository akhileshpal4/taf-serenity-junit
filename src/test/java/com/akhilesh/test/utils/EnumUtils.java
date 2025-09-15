package com.akhilesh.test.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@UtilityClass
public final class EnumUtils {

    /**
     * Retrieves the name of the given enum constant.
     *
     * @param enumType the enum class
     * @param <T> the enum type
     * @return list of all enum constant names
     */
    public static <T extends Enum<T>> List<T> getNames(Class<T> enumType) {
        return Arrays.stream(enumType.getEnumConstants()).toList();
    }

    /**
     * Finds an enum member by string name (case insensitive).
     *
     * @param name the name to search for (case insensitive)
     * @param enumType the enum class
     * @param <T> the enum type
     * @return Optional containing the matching enum constant, or empty if not found
     */
    public static <T extends Enum<T>> Optional<T> fromText(String name, Class<T> enumType) {

        return StringUtils.isBlank(name)
                ?Optional.empty()
                :Arrays.stream(enumType.getEnumConstants())
                .filter(enumConstant -> enumConstant.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
