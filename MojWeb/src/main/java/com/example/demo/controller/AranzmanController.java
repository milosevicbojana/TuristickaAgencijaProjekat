package com.example.demo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.example.demo.DTO.AranzmanDTO;
import com.example.demo.converter.MyConverter;
import com.example.demo.service.AranzmanService;
import com.example.demo.service.KategorijaService;

import jakarta.validation.Valid;
import model.Aranzman;
import model.Kategorija;

@Controller
public class AranzmanController {

	@Autowired
	private AranzmanService aranzmanService;

	@Autowired
	private KategorijaService kategorijaService;
	
	@Autowired
	private MyConverter myConverter;

	@GetMapping({ "/", "/index" })
	public String prikaziPocetnuStranu(Model model) {
		model.addAttribute("aranzmani", aranzmanService.getSviAranzmani());
		model.addAttribute("kategorije", kategorijaService.getKategorije());

		model.addAttribute("filterNaziv", "");
		model.addAttribute("filterKategorijaId", null);
		model.addAttribute("filterDatumOd", "");
		model.addAttribute("filterDatumDo", "");

		return "index";
	}

	@GetMapping("/filter")
	public String filterAranzmane(@RequestParam(required = false) String naziv,
			@RequestParam(required = false) Long kategorijaId, @RequestParam(required = false) String datumOd,
			@RequestParam(required = false) String datumDo, @RequestParam(required = false) BigDecimal cenaOd,
			@RequestParam(required = false) BigDecimal cenaDo, @RequestParam String tipStranice, Model model) {

		List<Aranzman> filtrirani = aranzmanService.filtrirajAranzmane(naziv, kategorijaId, datumOd, datumDo, cenaOd, cenaDo);
		model.addAttribute("aranzmani", filtrirani);
		model.addAttribute("kategorije", kategorijaService.getKategorije());

		model.addAttribute("filterNaziv", naziv != null ? naziv : "");
		model.addAttribute("filterKategorijaId", kategorijaId);
		model.addAttribute("filterDatumOd", datumOd != null ? datumOd : "");
		model.addAttribute("filterDatumDo", datumDo != null ? datumDo : "");
		model.addAttribute("filterCenaOd", cenaOd);
		model.addAttribute("filterCenaDo", cenaDo);

		switch (tipStranice) {
		case "user":
			return "korisnici/UserPocetna";
		case "admin":
			return "korisnici/AdminPocetna";
		case "index":
		default:
			return "index";
		}
	}

	@GetMapping("/korisnici/user")
	public String prikaziUserPocetnu(Model model) {
		model.addAttribute("aranzmani", aranzmanService.getSviAranzmani());
		model.addAttribute("kategorije", kategorijaService.getKategorije());
		return "korisnici/UserPocetna";
	}
	
	@GetMapping("/aranzman/{id}")
	public String prikaziDetaljeAranzmana(@PathVariable Long id, Model model) {
		Aranzman aranzman = aranzmanService.pronadjiPoId(id);
//		if (aranzman == null) {
//			return "redirect:/korisnici/user";
//		}
		model.addAttribute("aranzman", aranzman);
		return "korisnik/AranzmanDetalji";
	}

	@GetMapping("/korisnici/admin")
	public String prikaziAdminPocetnu(Model model) {
		model.addAttribute("aranzmani", aranzmanService.getSviAranzmani());
		model.addAttribute("kategorije", kategorijaService.getKategorije());
		return "korisnici/AdminPocetna";
	}
	
	@GetMapping("/admin/obrisiAranzman/{id}")
	public String obrisiAranzman(@PathVariable Long id) {
		aranzmanService.obrisiPoId(id);
		return "redirect:/korisnici/admin";
	}

	@GetMapping("/admin/izmeniAranzman/{id}")
	public String prikaziFormuZaIzmenu(@PathVariable Long id, Model model) {
		Aranzman aranzman = aranzmanService.pronadjiPoId(id);
		model.addAttribute("aranzman", aranzman);
		model.addAttribute("kategorije", kategorijaService.getKategorije());
		return "admin/IzmeniAranzman";
	}

	@PostMapping("/admin/sacuvajIzmeneAranzmana")
	public String sacuvajIzmeneAranzmana(@RequestParam Long id, 
			@RequestParam String naziv, 
			@RequestParam String opis, 
			@RequestParam BigDecimal cena, 
			@RequestParam int slobodnaMesta, 
			@RequestParam String datumPocetka,
			@RequestParam String datumZavrsetka, 
			@RequestParam Long kategorijaId) {
		Aranzman aranzman = aranzmanService.pronadjiPoId(id);
		
		//if (aranzman != null) {
			aranzman.setNaziv(naziv);
			aranzman.setOpis(opis);
			aranzman.setCena(cena);
			aranzman.setSlobodnaMesta(slobodnaMesta);
			aranzman.setDatumPocetka(myConverter.convert(datumPocetka));
			aranzman.setDatumZavrsetka(myConverter.convert(datumZavrsetka));

			if (kategorijaId != null && kategorijaId != 0) {
				Kategorija kat = kategorijaService.pronadjiPoId(kategorijaId);
				aranzman.setKategorija(kat);
			}

			aranzmanService.sacuvaj(aranzman);
		//}

		return "redirect:/korisnici/admin";
	}

	@GetMapping("/dodajAranzman")
	public String prikaziFormuZaDodavanje(Model model) {
		model.addAttribute("aranzman", new AranzmanDTO());
		model.addAttribute("kategorije", kategorijaService.getKategorije());
		return "admin/DodajAranzman";
	}

	@PostMapping("/admin/sacuvajAranzman")
	public String sacuvajAranzman(@Valid @ModelAttribute("aranzman") AranzmanDTO aranzmanDTO, BindingResult result,
			Model model) {
		
		if (aranzmanDTO.getDatumPocetka() != null && aranzmanDTO.getDatumZavrsetka() != null) {
	        if (aranzmanDTO.getDatumPocetka().after(aranzmanDTO.getDatumZavrsetka())) {
	            result.rejectValue("datumPocetka", "error.datumPocetka",
	                "Datum početka mora biti pre datuma završetka.");
	        }
	    }

		if (result.hasErrors()) {
			model.addAttribute("kategorije", kategorijaService.getKategorije());
			return "admin/DodajAranzman";
		}

		Aranzman aranzman = new Aranzman();
		aranzman.setNaziv(aranzmanDTO.getNaziv());
		aranzman.setOpis(aranzmanDTO.getOpis());
		aranzman.setCena(aranzmanDTO.getCena());
		aranzman.setSlobodnaMesta(aranzmanDTO.getSlobodnaMesta());
		aranzman.setDatumPocetka(aranzmanDTO.getDatumPocetka());
		aranzman.setDatumZavrsetka(aranzmanDTO.getDatumZavrsetka());

		if (aranzmanDTO.getKategorija() != null && aranzmanDTO.getKategorija().getId() > 0) {
			Kategorija kat = kategorijaService.pronadjiPoId(aranzmanDTO.getKategorija().getId());
			aranzman.setKategorija(kat);
		}

		if (aranzmanDTO.getSlobodnaMesta() == null) {
			model.addAttribute("error", "Morate uneti broj slobodnih mesta");
			return "admin/DodajAranzman";
		}

		aranzmanService.sacuvaj(aranzman);

		return "redirect:/korisnici/admin";
	}

}
