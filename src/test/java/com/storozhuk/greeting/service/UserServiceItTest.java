package com.storozhuk.greeting.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.storozhuk.greeting.dto.UserDto;
import com.storozhuk.greeting.model.User;
import com.storozhuk.greeting.repository.UserRepository;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class UserServiceItTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private Long savedUserId;

    @AfterEach
    void cleanUp() {
        // Make sure we don't leave test data behind in the real DB
        if (savedUserId != null) {
            userRepository.deleteById(savedUserId);
            savedUserId = null;
        }
    }

    @Test
    void save_shouldPersistUserInDatabase() {
        UserDto userDto = new UserDto(null, "John Doe");

        userService.save(userDto);

        User found = StreamSupport.stream(userRepository.findAll().spliterator(), false)
            .filter(u -> "John Doe".equals(u.getName()))
            .findFirst()
            .orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("John Doe");

        savedUserId = found.getId();
    }

    @Test
    void findById_shouldReturnPersistedUser() {
        UserDto userDto = new UserDto(null, "Jane Doe");
        userService.save(userDto);

        User saved = StreamSupport.stream(userRepository.findAll().spliterator(), false)
            .filter(u -> "Jane Doe".equals(u.getName()))
            .findFirst()
            .orElseThrow();

        savedUserId = saved.getId();

        User found = userService.findById(savedUserId);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(savedUserId);
        assertThat(found.getName()).isEqualTo("Jane Doe");
    }

    @Test
    void findById_shouldReturnNullWhenUserDoesNotExist() {
        User found = userService.findById(-999L);

        assertThat(found).isNull();
    }

    @Test
    void delete_shouldRemoveUserFromDatabase() {
        UserDto userDto = new UserDto(null, "Delete Me");
        userService.save(userDto);

        User saved = StreamSupport.stream(userRepository.findAll().spliterator(), false)
            .filter(u -> "Delete Me".equals(u.getName()))
            .findFirst()
            .orElseThrow();

        Long id = saved.getId();

        userService.delete(id);

        User found = userService.findById(id);
        assertThat(found).isNull();

        // no need to clean up since it's already deleted
        savedUserId = null;
    }
}

