package com.fitlog.web;

import com.fitlog.routine.RoutineForm;
import com.fitlog.routine.RoutineService;
import com.fitlog.security.UserPrincipal;
import com.fitlog.workout.Workout;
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

@Controller
@RequestMapping("/routines")
public class RoutineController {

    private final RoutineService routineService;

    public RoutineController(RoutineService routineService) {
        this.routineService = routineService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("routines", routineService.listForUser(principal.getId()));
        model.addAttribute("form", new RoutineForm(null));
        return "routines/list";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal UserPrincipal principal,
                         @Valid @ModelAttribute("form") RoutineForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("routines", routineService.listForUser(principal.getId()));
            return "routines/list";
        }
        routineService.create(principal.getId(), form.getName());
        redirectAttributes.addFlashAttribute("success", "Routine created.");
        return "redirect:/routines";
    }

    @PostMapping("/from-workout/{workoutId}")
    public String saveFromWorkout(@PathVariable Long workoutId,
                                  @RequestParam("name") String name,
                                  @AuthenticationPrincipal UserPrincipal principal,
                                  RedirectAttributes redirectAttributes) {
        routineService.saveFromWorkout(principal.getId(), workoutId, name);
        redirectAttributes.addFlashAttribute("success", "Saved as routine.");
        return "redirect:/workouts/" + workoutId;
    }

    @PostMapping("/{id}/start")
    public String start(@PathVariable Long id,
                        @AuthenticationPrincipal UserPrincipal principal) {
        Workout workout = routineService.startWorkout(principal.getId(), id);
        return "redirect:/workouts/" + workout.getId();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        routineService.delete(principal.getId(), id);
        redirectAttributes.addFlashAttribute("success", "Routine deleted.");
        return "redirect:/routines";
    }
}
