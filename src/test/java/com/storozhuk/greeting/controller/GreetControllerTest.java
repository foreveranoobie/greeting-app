package com.storozhuk.greeting.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GreetController.class)
class GreetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void greet_withValidName_returnsGreeting() throws Exception {
        mockMvc.perform(get("/greet").param("name", "Alice"))
            .andExpect(status().isOk())
            .andExpect(content().string("Hello, Alice!"));
    }

    /**
     * 
     * @throws Exception
     */
    @Test
    void greet_withEmptyName_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/greet").param("name", ""))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("name must not be empty")));
    }

    @Test
    void greet_withBlankName_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/greet").param("name", "   "))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("name must not be empty")));
    }

    @Test
    void greet_withMissingNameParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/greet"))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("Missing required parameter: name")));
    }
}