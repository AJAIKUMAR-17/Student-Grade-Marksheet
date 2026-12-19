package StudentMarksheet;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class InstitutionController {

    private final InstitutionSettingsRepository repository;

    public InstitutionController(InstitutionSettingsRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/institution")
    public String showInstitutionForm(Model model) {
        InstitutionSettings settings = repository.findById(1L)
                .orElse(new InstitutionSettings());

        model.addAttribute("settings", settings);

        return "institution";
    }

    @PostMapping("/saveInstitution")
public String saveInstitution(@ModelAttribute InstitutionSettings settings) {

    InstitutionSettings existing = repository.findAll()
            .stream()
            .findFirst()
            .orElse(null);

    if (existing == null) {
        settings.setId(null);
        repository.save(settings);
    } else {
        existing.setInstitutionName(settings.getInstitutionName());
        repository.save(existing);
    }

    return "redirect:/";
}
}
