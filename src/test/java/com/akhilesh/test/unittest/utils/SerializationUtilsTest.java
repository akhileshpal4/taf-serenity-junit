package com.akhilesh.test.unittest.utils;

import com.akhilesh.test.utils.SerializationUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SerializationUtilsTest {

    @Test
    void serializesAndDeserializesAnObject() {
        Person person = new Person("Ada", 37);

        assertThat(SerializationUtils.serializeToString(person))
                .isEqualTo("{\"name\":\"Ada\",\"age\":37}");
        assertThat(SerializationUtils.deserializeToType(
                "{\"name\":\"Ada\",\"age\":37,\"extra\":true}", Person.class))
                .isEqualTo(person);
    }

    @Test
    void deserializesListsAndReturnsNullForBlankInput() {
        assertThat(SerializationUtils.deserializeToListOrFail(
                "[{\"name\":\"Ada\",\"age\":37},{\"name\":\"Grace\",\"age\":40}]", Person.class))
                .containsExactly(new Person("Ada", 37), new Person("Grace", 40));
        assertThat(SerializationUtils.deserializeToListOrFail(" ", Person.class)).isNull();
        assertThat(SerializationUtils.deserializeToTypeOrFail("", Person.class)).isNull();
        assertThat(SerializationUtils.serializeToString(null)).isEmpty();
    }

    @Test
    void throwsForInvalidJsonAndNullListType() {
        assertThatThrownBy(() -> SerializationUtils.deserializeToListOrFail("[", Person.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Failed to deserialize");
        assertThatThrownBy(() -> SerializationUtils.deserializeToListOrFail("[]", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Type must not be null");
    }

    @Test
    void safeDeserializationReturnsNullOnFailure() {
        assertThat(SerializationUtils.deserializeToType("not-json", Person.class)).isNull();
        assertThat(SerializationUtils.deserializeToList("[", Person.class)).isNull();
    }

    private record Person(String name, int age) {
    }
}
