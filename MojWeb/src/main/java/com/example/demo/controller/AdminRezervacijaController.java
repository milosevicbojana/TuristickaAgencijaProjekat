package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.service.AranzmanService;
import com.example.demo.service.RezervacijaService;

import jakarta.servlet.http.HttpServletResponse;
import model.Aranzman;
import model.Rezervacija;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;

import java.io.OutputStream;

@Controller
@RequestMapping("/admin")
public class AdminRezervacijaController {

	@Autowired
	private RezervacijaService rezervacijaService;

	@Autowired
	private AranzmanService aranzmanService;

	@GetMapping("/rezervacije")
	public String prikaziSveRezervacije(Model model) {
		List<Rezervacija> rezervacije = rezervacijaService.getSveRezervacije();
		model.addAttribute("rezervacije", rezervacije);
		model.addAttribute("aranzmani", aranzmanService.getSviAranzmani());
		return "admin/PregledRezervacija";
	}

	@GetMapping("/rezervacije/filter")
	public String filterRezervacije(@RequestParam(required = false) Long aranzmanId, Model model) {

		List<Aranzman> aranzmani = aranzmanService.getSviAranzmani();
		model.addAttribute("aranzmani", aranzmani);

		List<Rezervacija> rezervacije;
		if (aranzmanId != null) {
			rezervacije = rezervacijaService.getRezervacijeZaAranzman(aranzmanId);
		} else {
			rezervacije = rezervacijaService.getSveRezervacije();
		}
		model.addAttribute("rezervacije", rezervacije);
		model.addAttribute("selectedAranzmanId", aranzmanId);

		return "admin/PregledRezervacija";
	}

	@PostMapping("/rezervacije/status/{id}")
	public String promeniStatusRezervacije(@PathVariable Long id, @RequestParam String status) {
		rezervacijaService.azurirajStatus(id, status);
		return "redirect:/admin/rezervacije";
	}

	@PostMapping("/rezervacije/otkazi/{id}")
	public String otkaziRezervacijuAdmin(@PathVariable Long id) {
		Rezervacija rezervacija = rezervacijaService.pronadjiPoId(id);
		//if (rezervacija != null) {
			Aranzman aranzman = rezervacija.getAranzman();

			aranzman.setSlobodnaMesta(aranzman.getSlobodnaMesta() + rezervacija.getBrojOsoba());
			aranzmanService.sacuvaj(aranzman);

			rezervacijaService.obrisiRezervaciju(id);
		//}

		return "redirect:/admin/rezervacije";
	}

	@PostMapping("/rezervacije/obrisi/{id}")
	public String obrisiRezervaciju(@PathVariable Long id) {
		rezervacijaService.obrisiRezervaciju(id);
		return "redirect:/admin/rezervacije";
	}

	@GetMapping("/izvestaj/aranzman/{id}")
	public void generisiIzvestaj(@PathVariable() Long id, HttpServletResponse response, Model model){

		try {
			JasperPrint jasperReport = rezervacijaService.kreirajIzvestajZaAranzman(id);
			response.setContentType("text/html");
			response.setContentType("application/x-download");
			response.setHeader("Content-Disposition", "attachment; filename=Rezervacije_Aranzman_" + id + ".pdf");
			OutputStream out = response.getOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperReport, out);
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
