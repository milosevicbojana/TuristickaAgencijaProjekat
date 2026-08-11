package com.example.demo.controller;

import java.io.OutputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.service.AranzmanService;
import com.example.demo.service.RezervacijaService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.Aranzman;
import model.Korisnik;
import model.Rezervacija;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;

@Controller
@RequestMapping("/korisnikRez")
public class RezervacijaController {

    @Autowired
    private RezervacijaService rezervacijaService;

    @Autowired
    private AranzmanService aranzmanService;
    
    @GetMapping("/rezervacije")
	public String prikaziRezervacijeKorisnika(HttpSession session, Model model) {
	    Korisnik korisnik = (Korisnik) session.getAttribute("ulogovan");
	    if (korisnik == null) {
	    	return "redirect:/index";
        }

	    List<Rezervacija> rezervacije = rezervacijaService.getRezervacijeZaKorisnika(korisnik.getId());
	    model.addAttribute("rezervacije", rezervacije);

	    return "korisnik/Rezervacije";
	}
    
    @PostMapping("/rezervisi/{id}")
    public String rezervisi(@PathVariable Long id, @RequestParam int brojMesta, HttpSession session, Model model) {

        Korisnik korisnik = (Korisnik) session.getAttribute("ulogovan");
        if (korisnik == null) {
        	//moled.addAttribute("id", korisnik.getId());
            return "redirect:/index"; //return "/korisnik/rezervisi/{id}"; ili "redirect:/korisnici/user?error=noSeats";
        }

        Aranzman aranzman = aranzmanService.pronadjiPoId(id);
        if (aranzman == null || brojMesta <= 0 || aranzman.getSlobodnaMesta() < brojMesta) {
            return "redirect:/korisnici/user";//?error=noSeats"; //vidi sta je user
        }
        
        //aranzmanService.sacuvaj(aranzman);

        rezervacijaService.napraviRezervaciju(korisnik, aranzman, brojMesta);

        return "redirect:/korisnici/user";//?success=ok";
    }
    
    @PostMapping("/otkaziRezervaciju/{id}")
    public String otkaziRezervaciju(@PathVariable Long id, HttpSession session) {

        Korisnik korisnik = (Korisnik) session.getAttribute("ulogovan");

        Rezervacija rezervacija = rezervacijaService.pronadjiPoId(id);
        if (rezervacija == null || rezervacija.getKorisnik().getId() != korisnik.getId()) {
            return "redirect:/korisnikRez/rezervacije";//?error=noAccess";
        }

        Aranzman aranzman = rezervacija.getAranzman();
        aranzman.setSlobodnaMesta(aranzman.getSlobodnaMesta() + rezervacija.getBrojOsoba());
        aranzmanService.sacuvaj(aranzman);

        rezervacijaService.obrisiRezervaciju(id);

        return "redirect:/korisnikRez/rezervacije";//?success=otkazano";
    }
    
    @GetMapping("/izvestaj/rezervacija/{id}")
	public void generisiIzvestaj(@PathVariable() Long id, HttpServletResponse response, Model model){
		try {
			JasperPrint jasperReport = rezervacijaService.kreirajIzvestajZaRezervaciju(id);
			response.setContentType("text/html");
			response.setContentType("application/x-download");
			response.setHeader("Content-Disposition", "attachment; filename=Rezervacija_Korisnika_" + id + ".pdf");
			OutputStream out = response.getOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperReport, out);
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
