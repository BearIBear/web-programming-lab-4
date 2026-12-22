package ru.itmo.web.lab4;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LabController {
    private final HistoryBean history;

    public LabController(HistoryBean history) {
        this.history = history;
    }

    @GetMapping("/")
    public String statistics(Model model) {
        model.addAttribute("stats", history.snapshot());
        return "statistics";
    }

    @PostMapping("/clear")
    public String clear() {
        history.clear();
        return "redirect:/";
    }

    @GetMapping("/points")
    public String points(Model model) {
        fillPointsModel(model);
        return "points";
    }

    @PostMapping("/points")
    public String check(@RequestParam MultiValueMap<String, String> parameters, Model model,
                        HttpServletResponse response, RedirectAttributes redirect) {
        try {
            List<PointInput> points = PointInput.readForm(parameters);
            List<PointResult> results = history.addAll(points);
            redirect.addFlashAttribute("lastResults", results);
            redirect.addFlashAttribute("selectedRadius", results.get(0).getR());
            return "redirect:/points";
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", e.getMessage());
            fillPointsModel(model);
            return "points";
        }
    }

    @PostMapping("/points/graph")
    public String checkGraph(@RequestParam MultiValueMap<String, String> parameters, Model model) {
        try {
            history.add(PointInput.readGraph(parameters));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        model.addAttribute("results", history.snapshot().results());
        return "points :: history";
    }

    private void fillPointsModel(Model model) {
        HistoryBean.Snapshot snapshot = history.snapshot();
        model.addAttribute("results", snapshot.results());
        model.addAttribute("xValues", PointInput.X_VALUES);
        model.addAttribute("rValues", PointInput.R_VALUES);
        model.addAttribute("graphLimit", PointInput.GRAPH_LIMIT);
        model.addAttribute("maxLength", PointInput.MAX_LENGTH);
        model.addAttribute("variant", System.getProperty("lab4.variant", "566641"));

        if (!model.containsAttribute("selectedRadius")) {
            PointResult last = snapshot.results().isEmpty() ? null : snapshot.results().get(0);
            model.addAttribute("selectedRadius", last == null ? "" : last.getR());
        }
    }
}
