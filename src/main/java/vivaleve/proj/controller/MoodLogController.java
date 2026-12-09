package vivaleve.proj.controller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vivaleve.proj.config.CurrentUser;
import vivaleve.proj.dto.MoodLogDto;
import vivaleve.proj.model.enums.Activity;
import vivaleve.proj.model.enums.MoodType;
import vivaleve.proj.service.MoodLogService;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/v1/mood-logs")
@RequiredArgsConstructor
public class MoodLogController {

    private final MoodLogService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MoodLogDto.MoodLogResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @NotNull MoodType mood,
            @RequestParam(required = false) @Size(max = 500) String note,
            @RequestParam(required = false) Set<Activity> activities,
            @RequestParam(required = false) MultipartFile image) {

        var response = service.create(CurrentUser.id(jwt) , new MoodLogDto.MoodLogRequest(mood, note, activities), image);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/today")
    public List<MoodLogDto.MoodLogResponse> today(
            @AuthenticationPrincipal Jwt jwt) {

        return service.getToday(CurrentUser.id(jwt));
    }

    @GetMapping
    public Page<MoodLogDto.MoodLogResponse> history(@AuthenticationPrincipal Jwt jwt, Pageable pageable) {
        return service.history(CurrentUser.id(jwt), pageable);
    }

    /**
     * GET /v1/mood-logs/all[?from=AAAA-MM-DD] — todos os registros do usuário, do mais recente
     * para o mais antigo. Com {@code from}, só os de {@code logDate >= from} (a aba Histórico
     * do app pede os últimos 3 meses).
     */
    @GetMapping("/all")
    public List<MoodLogDto.MoodLogResponse> listAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from) {
        return service.listAll(CurrentUser.id(jwt), from);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MoodLogDto.MoodLogResponse> update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestParam @NotNull MoodType mood,
            @RequestParam(required = false) @Size(max = 500) String note,
            @RequestParam(required = false) Set<Activity> activities,
            @RequestParam(required = false) MultipartFile image) {

        var response = service.update(
                CurrentUser.id(jwt),
                id,
                new MoodLogDto.MoodLogRequest(mood, note, activities),
                image
        );

        return ResponseEntity.ok(response);
    }

    // Não há rota para apagar registro de humor: o histórico não pode ser apagado pelo app
    // (DELETE /v1/mood-logs/{id} responde 405).
}

