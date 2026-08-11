package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.DTO.KorisnikDTO;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.KorisnikService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import model.Korisnik;

@Controller
@RequestMapping("/korisnici")
public class KorisnikController {

	@Autowired
	private KorisnikService korisnikService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@GetMapping("/login")
	public String loginPage() {
		return "logIn/login";
	}

	@GetMapping("/login1")
	public String loginUser(HttpServletRequest request) {
		
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
		    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
		    Korisnik korisnik = userDetails.getKorisnik();
		    request.getSession().setAttribute("ulogovan", korisnik);

		    if (korisnik.getUloga().getNaziv().equalsIgnoreCase("ADMIN")) {
		        return "redirect:/korisnici/admin";
		    } else if (korisnik.getUloga().getNaziv().equalsIgnoreCase("USER")) {
		        return "redirect:/korisnici/user";
		    } else {
		        return "logIn/login";
		    }

		} else {
		    return "logIn/login";
		}
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/index";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("korisnik", new KorisnikDTO());
		model.addAttribute("uloge", korisnikService.getSveUloge());
		return "logIn/register";
	}

	@PostMapping("/register1")
	public String registerUser(@Valid @ModelAttribute("korisnik") KorisnikDTO korisnikDTO, BindingResult result,
			Model model, RedirectAttributes redirectAttributes) {

		if (result.hasErrors()) {
			model.addAttribute("uloge", korisnikService.getSveUloge());
			return "logIn/register";
		}

		if (korisnikService.postojiKorisnickoIme(korisnikDTO.getKorisnickoIme())) {
			model.addAttribute("error", "Korisničko ime već postoji!");
			model.addAttribute("uloge", korisnikService.getSveUloge());
			return "logIn/register";
		}

		if (korisnikService.postojiEmail(korisnikDTO.getEmail())) {
			model.addAttribute("error", "Email je vec koriscen!");
			model.addAttribute("uloge", korisnikService.getSveUloge());
			return "logIn/register";
		}

		Korisnik korisnik = new Korisnik();
		korisnik.setKorisnickoIme(korisnikDTO.getKorisnickoIme());
		korisnik.setEmail(korisnikDTO.getEmail());
		korisnik.setLozinka(passwordEncoder.encode(korisnikDTO.getLozinka()));
		korisnik.setUloga(korisnikDTO.getUloga());

		korisnikService.sacuvajKorisnika(korisnik);

		redirectAttributes.addFlashAttribute("success", "Uspešno ste registrovani! Možete se prijaviti.");
		return "redirect:/korisnici/login1";
	}
}
