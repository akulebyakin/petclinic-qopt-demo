package org.springframework.samples.petclinic.insurance;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class InsuranceController {

	private final InsuranceService insurance;

	InsuranceController(InsuranceService insurance) {
		this.insurance = insurance;
	}

	@GetMapping("/insurance")
	String offer(@RequestParam(defaultValue = "1") int petId, Model model) {
		model.addAttribute("offer", insurance.offer(petId));
		return "insurance/offer";
	}

}
