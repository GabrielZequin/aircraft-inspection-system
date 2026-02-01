package com.soenas.aircraft.inspection.controller;

import com.soenas.aircraft.inspection.model.Role;
import com.soenas.aircraft.inspection.model.User;
import com.soenas.aircraft.inspection.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserController(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // Listado
    @GetMapping
    public String list(Model model,
                       @AuthenticationPrincipal org.springframework.security.core.userdetails.User me) {
        model.addAttribute("users", repo.findAll());

        Role meRole = null;
        if (me != null) {
            String a = me.getAuthorities().stream()
                    .findFirst().map(x -> x.getAuthority()).orElse(null);
            if (a != null && a.startsWith("ROLE_")) {
                meRole = Role.valueOf(a.substring("ROLE_".length()));
            }
        }
        model.addAttribute("meRole", meRole);

        return "users/list";
    }

    // Form nuevo usuario
    @GetMapping("/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        return "users/form";
    }

    // Guardar nuevo usuario
    @PostMapping
    public String saveUser(@ModelAttribute User user, @RequestParam String rawPassword) {

        user.setPasswordHash(encoder.encode(rawPassword));
        user.setEnabled(true);
        repo.save(user);

        return "redirect:/users";
    }

    // Form editar usuario
    @GetMapping("/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {

        var user = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        model.addAttribute("user", user);
        model.addAttribute("roles", Role.values());

        return "users/edit";
    }

    // Actualizar usuario
    @PostMapping("/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute User formUser,
                             @RequestParam(required = false) String rawPassword) {

        var user = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        user.setUsername(formUser.getUsername());
        user.setRole(formUser.getRole());
        user.setEnabled(formUser.isEnabled());

        // Si se ingresó nueva password → actualizar
        if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPasswordHash(encoder.encode(rawPassword));
        }

        repo.save(user);
        return "redirect:/users";
    }
    //Borrar Usuario
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             @AuthenticationPrincipal org.springframework.security.core.userdetails.User me) {

        // Evitar que un usuario se borre a sí mismo
        if (me != null) {
            var current = repo.findByUsername(me.getUsername()).orElse(null);
            if (current != null && current.getId().equals(id)) {
                return "redirect:/users?error=selfdelete";
            }
        }

        repo.deleteById(id);
        return "redirect:/users";
    }

}

