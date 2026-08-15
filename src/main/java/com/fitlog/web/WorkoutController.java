package com.fitlog.web;

import com.fitlog.exercise.ExerciseService;
import com.fitlog.security.UserPrincipal;
import com.fitlog.workout.AddExerciseForm;
import com.fitlog.workout.AddSetForm;
import com.fitlog.workout.ExerciseSetRepository;
import com.fitlog.workout.Workout;
import com.fitlog.workout.WorkoutExercise;
import com.fitlog.workout.WorkoutForm;
import com.fitlog.workout.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final ExerciseService exerciseService;

    public WorkoutController(WorkoutService workoutService, ExerciseService exerciseService) {
        this.workoutService = workoutService;
        this.exerciseService = exerciseService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        List<Workout> workouts = workoutService.listForUser(principal.getId());
        model.addAttribute("workouts", workouts);
        model.addAttribute("totalWorkouts", workouts.size());
        model.addAttribute("totalVolume", workouts.stream().mapToDouble(Workout::totalVolume).sum());
        model.addAttribute("totalSets", workouts.stream()
                .flatMap(w -> w.getWorkoutExercises().stream())
                .mapToLong(we -> we.getSets().size())
                .sum());
        return "workouts/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new WorkoutForm(null, LocalDate.now(), null));
        model.addAttribute("formAction", "/workouts");
        model.addAttribute("formTitle", "Log a workout");
        return "workouts/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") WorkoutForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/workouts");
            model.addAttribute("formTitle", "Log a workout");
            return "workouts/form";
        }
        Workout workout = workoutService.create(principal.getId(), form);
        return "redirect:/workouts/" + workout.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserPrincipal principal,
                           Model model) {
        Workout workout = workoutService.getForUser(id, principal.getId());
        model.addAttribute("form", new WorkoutForm(
                workout.getTitle(), workout.getWorkoutDate(), workout.getNotes()));
        model.addAttribute("formAction", "/workouts/" + id);
        model.addAttribute("formTitle", "Edit workout");
        return "workouts/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") WorkoutForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/workouts/" + id);
            model.addAttribute("formTitle", "Edit workout");
            return "workouts/form";
        }
        workoutService.update(principal.getId(), id, form);
        redirectAttributes.addFlashAttribute("success", "Workout updated.");
        return "redirect:/workouts/" + id;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model) {
        populateDetailModel(id, principal, model, new AddExerciseForm(null, null, null));
        return "workouts/detail";
    }

    @PostMapping("/{id}/exercises")
    public String addExercise(@PathVariable Long id,
                              @ModelAttribute AddExerciseForm form,
                              @AuthenticationPrincipal UserPrincipal principal,
                              RedirectAttributes redirectAttributes) {
        if (form.getExerciseId() == null) {
            redirectAttributes.addFlashAttribute("error", "Please select an exercise.");
            return "redirect:/workouts/" + id;
        }
        if ((form.getWeightKg() == null) != (form.getReps() == null)) {
            redirectAttributes.addFlashAttribute("error", "Enter both weight and reps, or leave both blank.");
            return "redirect:/workouts/" + id;
        }
        if (form.getWeightKg() != null && (form.getWeightKg() < 0 || form.getReps() < 1)) {
            redirectAttributes.addFlashAttribute("error", "Weight must be 0 or more and reps at least 1.");
            return "redirect:/workouts/" + id;
        }

        workoutService.addExercise(principal.getId(), id, form);
        redirectAttributes.addFlashAttribute("success", "Exercise added.");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/exercises/{workoutExerciseId}/sets")
    public String addSet(@PathVariable Long id,
                         @PathVariable Long workoutExerciseId,
                         @Valid @ModelAttribute("addSetForm") AddSetForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Enter a valid weight (0+) and reps (1+).");
            return "redirect:/workouts/" + id;
        }
        workoutService.addSet(principal.getId(), id, workoutExerciseId, form);
        redirectAttributes.addFlashAttribute("success", "Set added.");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/exercises/{workoutExerciseId}/sets/{setId}")
    public String updateSet(@PathVariable Long id,
                            @PathVariable Long workoutExerciseId,
                            @PathVariable Long setId,
                            @Valid @ModelAttribute AddSetForm form,
                            BindingResult bindingResult,
                            @AuthenticationPrincipal UserPrincipal principal,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Enter a valid weight (0+) and reps (1+).");
            return "redirect:/workouts/" + id;
        }
        workoutService.updateSet(principal.getId(), id, workoutExerciseId, setId, form);
        redirectAttributes.addFlashAttribute("success", "Set updated.");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/exercises/{workoutExerciseId}/move")
    public String moveExercise(@PathVariable Long id,
                               @PathVariable Long workoutExerciseId,
                               @RequestParam("direction") String direction,
                               @AuthenticationPrincipal UserPrincipal principal) {
        workoutService.moveExercise(principal.getId(), id, workoutExerciseId, "up".equalsIgnoreCase(direction));
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/exercises/{workoutExerciseId}/sets/{setId}/delete")
    public String removeSet(@PathVariable Long id,
                            @PathVariable Long workoutExerciseId,
                            @PathVariable Long setId,
                            @AuthenticationPrincipal UserPrincipal principal,
                            RedirectAttributes redirectAttributes) {
        workoutService.removeSet(principal.getId(), id, workoutExerciseId, setId);
        redirectAttributes.addFlashAttribute("success", "Set removed.");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/exercises/{workoutExerciseId}/delete")
    public String removeExercise(@PathVariable Long id,
                                 @PathVariable Long workoutExerciseId,
                                 @AuthenticationPrincipal UserPrincipal principal,
                                 RedirectAttributes redirectAttributes) {
        workoutService.removeExercise(principal.getId(), id, workoutExerciseId);
        redirectAttributes.addFlashAttribute("success", "Exercise removed.");
        return "redirect:/workouts/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        workoutService.delete(principal.getId(), id);
        redirectAttributes.addFlashAttribute("success", "Workout deleted.");
        return "redirect:/workouts";
    }

    private void populateDetailModel(Long id,
                                     UserPrincipal principal,
                                     Model model,
                                     AddExerciseForm addExerciseForm) {
        Workout workout = workoutService.getForUser(id, principal.getId());
        model.addAttribute("workout", workout);
        model.addAttribute("totalSets", workout.getWorkoutExercises().stream()
                .flatMap(we -> we.getSets().stream())
                .count());
        model.addAttribute("exercises", exerciseService.listForUser(principal.getId()));
        model.addAttribute("addExerciseForm", addExerciseForm);
        model.addAttribute("addSetForm", new AddSetForm(null, null));

        // "Last time" hint per exercise (most recent set logged in an earlier workout).
        Map<Long, ExerciseSetRepository.LastSet> lastSets = new HashMap<>();
        for (WorkoutExercise we : workout.getWorkoutExercises()) {
            exerciseService.lastSetBefore(principal.getId(), we.getExercise().getId(), id)
                    .ifPresent(last -> lastSets.put(we.getExercise().getId(), last));
        }
        model.addAttribute("lastSets", lastSets);
    }
}
