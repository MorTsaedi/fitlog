package com.fitlog.user;

import com.fitlog.exception.DuplicateEmailException;
import com.fitlog.exercise.ExerciseService;
import com.fitlog.security.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final ExerciseService exerciseService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       ExerciseService exerciseService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.exerciseService = exerciseService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationForm form) {
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new DuplicateEmailException("An account with that email already exists");
        }

        User user = userRepository.save(
                new User(form.getEmail(), passwordEncoder.encode(form.getPassword()), form.getDisplayName()));

        exerciseService.seedDefaultExercises(user);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with email " + email));
        return new UserPrincipal(user);
    }
}
