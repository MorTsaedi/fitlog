package com.fitlog.web;

import com.fitlog.bodyweight.BodyWeight;
import com.fitlog.bodyweight.BodyWeightService;
import com.fitlog.security.UserPrincipal;
import com.fitlog.stats.StatsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class HomeController {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MMM d");

    private final StatsService statsService;
    private final BodyWeightService bodyWeightService;

    public HomeController(StatsService statsService, BodyWeightService bodyWeightService) {
        this.statsService = statsService;
        this.bodyWeightService = bodyWeightService;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("stats", statsService.dashboard(principal.getId()));

        List<BodyWeight> weights = bodyWeightService.listForUser(principal.getId());
        model.addAttribute("latestWeight", weights.isEmpty() ? null : weights.get(0));
        model.addAttribute("previousWeight", weights.size() > 1 ? weights.get(1) : null);

        List<BodyWeight> ascending = new ArrayList<>(weights.stream().limit(14).toList());
        Collections.reverse(ascending);
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();
        for (BodyWeight w : ascending) {
            labels.add(w.getRecordedOn().format(LABEL));
            data.add(w.getWeightKg());
        }
        model.addAttribute("weightLabels", labels);
        model.addAttribute("weightData", data);

        return "dashboard";
    }
}
