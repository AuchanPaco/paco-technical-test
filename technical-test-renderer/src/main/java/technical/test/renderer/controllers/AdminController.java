package technical.test.renderer.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;
import technical.test.renderer.facades.FlightFacade;
import technical.test.renderer.viewmodels.CreateFlightForm;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final FlightFacade flightFacade;

    @GetMapping
    public Mono<String> showAdminForm(@RequestParam(required = false) String success,
                                      @RequestParam(required = false) String error,
                                      final Model model) {
        model.addAttribute("form", new CreateFlightForm());
        if (success != null) {
            model.addAttribute("success", success);
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        return Mono.just("pages/admin");
    }

    @PostMapping
    public Mono<String> createFlight(@ModelAttribute("form") CreateFlightForm form, Model model) {
        return flightFacade.createFlight(form)
                .then(Mono.just("redirect:/admin?success=Vol+créé+avec+succès+!"))
                .onErrorResume(e -> {
                    log.error("Erreur lors de la création du vol", e);
                    model.addAttribute("form", form);
                    model.addAttribute("error", e.getMessage());
                    return Mono.just("pages/admin");
                });
    }
}
