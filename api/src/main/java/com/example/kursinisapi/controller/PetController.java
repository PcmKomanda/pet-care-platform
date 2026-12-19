package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.PetRequest;
import com.example.kursinisapi.dto.PetResponse;
import com.example.kursinisapi.enums.UserRole;
import com.example.kursinisapi.model.Pet;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.PetRepository;
import com.example.kursinisapi.util.CurrentUser;
import com.example.kursinisapi.util.Res;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping(path = "/pets")
public class PetController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private PetRepository petRepo;

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<PetResponse> getPetById(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Pet> found = petRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Pet pet = found.get();
        if (!canView(user, pet)) return Res.forbidden();

        return ResponseEntity.ok(PetResponse.from(pet));
    }

    @GetMapping(value = "/me")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<PetResponse>> getCurrentUserPets(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(PetResponse.from(petRepo.findByOwner(user)));
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createPet(@RequestBody PetRequest request, HttpServletRequest httpRequest) {
        User owner = currentUser.from(httpRequest);
        if (owner == null) return Res.unauthorized();
        if (owner.getRole() != UserRole.PET_OWNER) return Res.forbidden("Only PET_OWNER accounts can have pets.");

        Pet pet;

        try {
            pet = new Pet(
                    request.getName(),
                    request.getDescription(),
                    request.getSpecies(),
                    request.getBreed(),
                    request.getBirthDate(),
                    request.getWeight(),
                    owner
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(PetResponse.from(petRepo.save(pet)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updatePet(@PathVariable int id, @RequestBody PetRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<Pet> found = petRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Pet pet = found.get();
        if (!isOwner(user, pet)) return Res.forbidden();

        try {
            pet.updateDetails(
                    request.getName(),
                    request.getDescription(),
                    request.getSpecies(),
                    request.getBreed(),
                    request.getBirthDate(),
                    request.getWeight()
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(PetResponse.from(petRepo.save(pet)));
    }

    @DeleteMapping(value = "/{id}")
    @Transactional
    public @ResponseBody ResponseEntity<Object> deletePet(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Pet> found = petRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Pet pet = found.get();
        if (!isOwner(user, pet)) return Res.forbidden();
        if (!pet.getReservations().isEmpty()) return Res.conflict("Pet still has reservations.");

        pet.changeOwner(null);
        petRepo.delete(pet);

        return Res.noContent();
    }

    private static boolean isOwner(User user, Pet pet) {
        return pet.getOwner() != null && pet.getOwner().getId() == user.getId();
    }

    private static boolean canView(User user, Pet pet) {
        if (isOwner(user, pet)) return true;

        return pet.getReservations().stream()
                .anyMatch(reservation -> reservation.getCaretaker() != null
                        && reservation.getCaretaker().getId() == user.getId());
    }
}
