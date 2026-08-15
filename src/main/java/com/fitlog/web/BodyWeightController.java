package com.fitlog.web;

import com.fitlog.bodyweight.BodyWeight;
import com.fitlog.bodyweight.BodyWeightForm;
import com.fitlog.bodyweight.BodyWeightService;
import com.fitlog.security.UserPrincipal;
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
import java.util.List;

@Controller
@RequestMapping("/bodyweight")
public class BodyWeightController {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MMM d");

    private final BodyWeightService bodyWeightService;

    public BodyWeightController(BodyWeightService bodyWeightService) {
        this.bodyWeightService = bodyWeightService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        populateModel(principal.getId(), model, new BodyWeightForm(null, LocalDate.now(), null));
        return "bodyweight/list";
    }

    @PostMapping
    public String add(@AuthenticationPrincipal UserPrincipal principal,
                      @Valid @ModelAttribute("form") BodyWeightForm form,
                      BindingResult bindingResult,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateModel(principal.getId(), model, form);
            return "bodyweight/list";
        }
        bodyWeightService.add(principal.getId(), form);
        redirectAttributes.addFlashAttribute("success", "Weight logged.");
        return "redirect:/bodyweight";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        bodyWeightService.delete(principal.getId(), id);
        redirectAttributes.addFlashAttribute("success", "Entry removed.");
        return "redirect:/bodyweight";
    }

    private void populateModel(Long userId, Model model, BodyWeightForm form) {
        List<BodyWeight> entries = bodyWeightService.listForUser(userId);
        model.addAttribute("entries", entries);
        model.addAttribute("form", form);
        model.addAttribute("latest", entries.isEmpty() ? null : entries.get(0));
        model.addAttribute("previous", entries.size() > 1 ? entries.get(1) : null);

        List<BodyWeight> ascending = new ArrayList<>(entries.stream().limit(14).toList());
        Collections.reverse(ascending);
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();
        for (BodyWeight e : ascending) {
            labels.add(e.getRecordedOn().format(LABEL));
            data.add(e.getWeightKg());
        }
        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartData", data);
    }
}
