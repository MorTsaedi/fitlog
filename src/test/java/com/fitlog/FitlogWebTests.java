package com.fitlog;

import com.fitlog.exercise.Exercise;
import com.fitlog.exercise.ExerciseService;
import com.fitlog.security.UserPrincipal;
import com.fitlog.user.RegistrationForm;
import com.fitlog.user.User;
import com.fitlog.user.UserService;
import com.fitlog.workout.AddExerciseForm;
import com.fitlog.workout.Workout;
import com.fitlog.workout.WorkoutForm;
import com.fitlog.workout.WorkoutService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:fitlog-web;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class FitlogWebTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private WorkoutService workoutService;

    @Autowired
    private ExerciseService exerciseService;

    @Test
    void loginAndRegisterPagesRender() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FitLog")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create your account")));
    }

    @Test
    void registerRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("displayName", "Web User")
                        .param("email", "web@example.com")
                        .param("password", "password123")
                        .param("confirmPassword", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));
    }

    @Test
    void authenticatedPagesRender() throws Exception {
        User u = userService.register(new RegistrationForm(
                "Page User", "page@example.com", "password123", "password123"));
        Workout workout = workoutService.create(u.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), null));
        Exercise bench = exerciseService.listForUser(u.getId()).stream()
                .filter(e -> e.getName().equals("Bench Press"))
                .findFirst()
                .orElseThrow();
        workoutService.addExercise(u.getId(), workout.getId(), new AddExerciseForm(bench.getId(), 60.0, 8));

        var principal = user(new UserPrincipal(u));

        mockMvc.perform(get("/").with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/workouts").with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/exercises").with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/workouts/{id}", workout.getId()).with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/workouts/{id}/edit", workout.getId()).with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/exercises/{id}", bench.getId()).with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/exercises/new").with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/routines").with(principal)).andExpect(status().isOk());
        mockMvc.perform(get("/bodyweight").with(principal)).andExpect(status().isOk());
    }
}
