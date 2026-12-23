package org.springframework.samples.petclinic.owner;

import java.util.ArrayList;
import java.util.List;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/owners/{ownerId}")
public class WeightHistoryController {

    private final WeightHistoryRepository weightHistories;
    private final PetRepository pets;
    private final OwnerRepository owners;

    @Autowired
    public WeightHistoryController(WeightHistoryRepository weightHistories,
                                   PetRepository pets,
                                   OwnerRepository owners) {
        this.weightHistories = weightHistories;
        this.pets = pets;
        this.owners = owners;
    }

    @ModelAttribute("owner")
    public Owner findOwner(@PathVariable("ownerId") int ownerId) {
        return this.owners.findById(ownerId);
    }

    // Вспомогательный класс для строки истории (замер + разница)
    public static class WeightRow {
        private final WeightHistory item;
        private final Double difference;

        public WeightRow(WeightHistory item, Double difference) {
            this.item = item;
            this.difference = difference;
        }

        public WeightHistory getItem() {
            return item;
        }

        public Double getDifference() {
            return difference;
        }
    }

    @GetMapping("/pets/{petId}/weights")
    public String showWeightHistory(@PathVariable("petId") int petId, ModelMap model) {
        Pet pet = this.pets.findById(petId);
        List<WeightHistory> history = this.weightHistories.findByPetIdOrderByDateAscIdAsc(petId);

        // Пересчёт разницы с предыдущим измерением
        List<WeightRow> rows = new ArrayList<>();
        for (int i = 0; i < history.size(); i++) {
            Double diff = null;
            if (i > 0) {
                double rawDiff = history.get(i).getWeightKg() - history.get(i - 1).getWeightKg();
                diff = Math.round(rawDiff * 100.0) / 100.0;
            }
            rows.add(new WeightRow(history.get(i), diff));
        }

        model.put("pet", pet);
        model.put("rows", rows);

        if (!model.containsAttribute("weightHistory")) {
            WeightHistory wh = new WeightHistory();
            wh.setPet(pet);
            model.put("weightHistory", wh);
        }
        return "pets/weightHistory";
    }

    @PostMapping("/pets/{petId}/weights")
    public String addWeight(@PathVariable("petId") int petId,
                            @Valid @ModelAttribute("weightHistory") WeightHistory weightHistory,
                            BindingResult result,
                            ModelMap model) {
        Pet pet = this.pets.findById(petId);
        weightHistory.setPet(pet);

        // Дополнительная проверка положительного значения массы
        if (weightHistory.getWeightKg() == null || weightHistory.getWeightKg() <= 0) {
            result.rejectValue("weightKg", "positive", "Масса должна быть больше нуля");
        }

        if (result.hasErrors()) {
            return showWeightHistory(petId, model);
        }

        this.weightHistories.save(weightHistory);
        // Редирект пересчитывает историю заново
        return "redirect:/owners/{ownerId}/pets/{petId}/weights";
    }

    @PostMapping("/pets/{petId}/weights/{weightId}/delete")
    public String deleteWeight(@PathVariable("petId") int petId,
                               @PathVariable("weightId") int weightId) {
        WeightHistory wh = this.weightHistories.findById(weightId);
        if (wh != null && wh.getPet() != null && wh.getPet().getId().equals(petId)) {
            this.weightHistories.delete(wh);
        }
        return "redirect:/owners/{ownerId}/pets/{petId}/weights";
    }
}