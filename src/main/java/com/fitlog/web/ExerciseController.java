package com.fitlog.web;

import com.fitlog.exercise.ExerciseCategory;
import com.fitlog.exercise.ExerciseForm;
import com.fitlog.exercise.ExerciseService;
import com.fitlog.exercise.MuscleGroup;
import com.fitlog.security.UserPrincipal;
import com.fitlog.workout.ExerciseSetRepository;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("exercises", exerciseService.listForUser(principal.getId()));
        model.addAttribute("muscleGroups", MuscleGroup.values());
        return "exercises/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model) {
        var exercise = exerciseService.getForUser(principal.getId(), id);
        var history = exerciseService.listSetHistory(principal.getId(), id);

        double bestWeight = history.stream()
                .mapToDouble(ExerciseSetRepository.SetHistoryEntry::getWeightKg)
                .max()
                .orElse(0);
        double bestOneRm = history.stream()
                .mapToDouble(h -> epley(h.getWeightKg(), h.getReps()))
                .max()
                .orElse(0);

        model.addAttribute("exercise", exercise);
        model.addAttribute("history", history);
        model.addAttribute("totalSets", history.size());
        model.addAttribute("bestWeight", bestWeight);
        model.addAttribute("bestOneRm", bestOneRm);
        addProgressChart(model, history);
        return "exercises/detail";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ExerciseForm(null, null, null, null));
        model.addAttribute("formAction", "/exercises");
        model.addAttribute("formTitle", "Add exercise");
        addSelectOptions(model);
        return "exercises/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ExerciseForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model) {
        if (bindingResult.hasErrors()) {
            addSelectOptions(model);
            return "exercises/form";
        }
        exerciseService.create(principal.getId(), form);
        return "redirect:/exercises";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserPrincipal principal,
                           Model model) {
        var exercise = exerciseService.getForUser(principal.getId(), id);
        model.addAttribute("form", new ExerciseForm(
                exercise.getName(), exercise.getMuscleGroup(), exercise.getCategory(), exercise.getDescription()));
        model.addAttribute("formAction", "/exercises/" + id);
        model.addAttribute("formTitle", "Edit exercise");
        addSelectOptions(model);
        return "exercises/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ExerciseForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserPrincipal principal,
                         Model model) {
        if (bindingResult.hasErrors()) {
            addSelectOptions(model);
            return "exercises/form";
        }
        exerciseService.update(principal.getId(), id, form);
        return "redirect:/exercises";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        exerciseService.delete(principal.getId(), id);
        redirectAttributes.addFlashAttribute("success", "Exercise deleted.");
        return "redirect:/exercises";
    }

    private void addSelectOptions(Model model) {
        model.addAttribute("muscleGroups", MuscleGroup.values());
        model.addAttribute("categories", ExerciseCategory.values());
    }

    private static double epley(double weight, int reps) {
        return reps <= 1 ? weight : weight * (1 + reps / 30.0);
    }

    private void addProgressChart(Model model, List<ExerciseSetRepository.SetHistoryEntry> history) {
        DateTimeFormatter label = DateTimeFormatter.ofPattern("MMM d");
        Map<Long, Double> bestPerWorkout = new LinkedHashMap<>(); // insertion order = date desc
        Map<Long, LocalDate> dates = new HashMap<>();
        for (var h : history) {
            double e = epley(h.getWeightKg(), h.getReps());
            bestPerWorkout.merge(h.getWorkoutId(), e, Math::max);
            dates.putIfAbsent(h.getWorkoutId(), h.getWorkoutDate());
        }

        List<Long> ids = new ArrayList<>(bestPerWorkout.keySet());
        if (ids.size() > 10) {
            ids = new ArrayList<>(ids.subList(0, 10));
        }
        Collections.reverse(ids);

        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();
        for (Long workoutId : ids) {
            labels.add(dates.get(workoutId).format(label));
            data.add(bestPerWorkout.get(workoutId));
        }
        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartData", data);
    }
}
