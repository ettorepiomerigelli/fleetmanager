package com.fleetmanager.services;

import com.fleetmanager.dto.VeicoloRequestDTO;
import com.fleetmanager.mapper.VeicoloMapper;
import com.fleetmanager.model.*;
import com.fleetmanager.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class VeicoloService {
    private final VeicoloRepository veicoloRepository;
    private final UtenteService utenteService; // Servizio per recuperare l'entità Amministratore
    private final AmministratoreService amministratoreService;
    private final BookingRepository  bookingRepository;
    private final PrenotazioneRepository prenotazioneRepository;
    private final ManutenzioneRepository manutenzioneRepository;
    private final PagamentoRepository pagamentoRepository;

    private Set<String> categorieValide = Set.of("auto economy", "auto premium", "furgone", "furgone commerciale");

    // --- Configurazione per il Salvataggio Immagini ---
    private final String IMAGE_UPLOAD_DIR = "src/main/resources/static/images/";
    private final String BASE_URL_PATH = "/images/";

    @Autowired
    public VeicoloService(VeicoloRepository veicoloRepository, UtenteService utenteService, AmministratoreService amministratoreService, BookingRepository bookingRepository, PrenotazioneRepository prenotazioneRepository, ManutenzioneRepository manutenzioneRepository, PagamentoRepository pagamentoRepository) {
        this.veicoloRepository = veicoloRepository;
        this.utenteService = utenteService;
        this.amministratoreService = amministratoreService;
        this.bookingRepository = bookingRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.manutenzioneRepository = manutenzioneRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_AMMINISTRATORE"));
    }

    private String getAuthenticatedUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : auth.getName();
    }

    // -------------------------------------------------------------------------
    // FIND METHODS
    // -------------------------------------------------------------------------

    /**
     * Recupera tutti i veicoli per la visualizzazione pubblica nel frontend.
     */
    public List<Veicolo> findAllPublic() {
        return veicoloRepository.findAll();
    }

    public List<Veicolo> findAll() {
        if (isAdmin()) {
            String adminEmail = getAuthenticatedUsername();
            return veicoloRepository.findByAmministratoreEmail(adminEmail);
        }
        throw new SecurityException("Accesso non autorizzato");
    }

    public List<Veicolo> findVeicoloByCategoria(String categoria) {
        if (categoria == null || categoria.isEmpty()) {
            throw new IllegalArgumentException("Categoria non può essere nulla o vuota");
        }
        String categoriaTrimmed = categoria.toLowerCase().trim();
        if (!(categorieValide.contains(categoriaTrimmed))) {
            throw new IllegalArgumentException("La categoria inserita non è tra quelle valide. Le valide sono: " + categorieValide);
        }
        if (isAdmin()) {
            String adminEmail = getAuthenticatedUsername();
            return veicoloRepository.findVeicoloByCategoriaAndAmministratoreEmail(categoria, adminEmail);
        }
        throw new SecurityException("Accesso non autorizzato");
    }

    public Optional<Veicolo> findById(String targa) {
        if (targa == null || targa.isEmpty()) {
            throw new IllegalArgumentException("La targa non può essere nulla o vuota");
        }
        if (targa.length() != 7) {
            throw new IllegalArgumentException("La targa è troppo breve o troppo lunga");
        }
        if (!(targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))) {
            throw new IllegalArgumentException("Formato della targa non valido");
        }

        Optional<Veicolo> veicoloOpt = veicoloRepository.findById(targa);
        if (veicoloOpt.isEmpty()) return veicoloOpt;

        return veicoloOpt;
    }

    public List<Veicolo> veicoliAssicurazioneScaduta(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return veicoloRepository.findVeicoloByScadenzaAssicurazioneBefore(date);
    }

    public List<Veicolo> veicoliRevisioneScaduta(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return veicoloRepository.findVeicoloByScadenzaRevisioneBefore(date);
    }

    // -------------------------------------------------------------------------
    // SAVE & DELETE METHODS
    // -------------------------------------------------------------------------

    /**
     * Salva il veicolo dopo aver gestito l'upload del file.
     */
    @Transactional
    public Veicolo saveWithImage(VeicoloRequestDTO requestDTO, MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("L'immagine del veicolo è obbligatoria.");
        }

        // ⚠️ VALIDAZIONE AGGIUNTIVA: Assicurati che il modello sia disponibile per nominarlo
        if (requestDTO.getModello() == null || requestDTO.getModello().trim().isEmpty()) {
            throw new IllegalArgumentException("Il modello è necessario per il nome del file immagine.");
        }

        // 1. Salva il file usando il modello come nome base
        String baseFileName = requestDTO.getModello().trim().replace(' ', '-'); // 'Alfa Giulia' -> 'Alfa-Giulia'
        String relativePath = saveImageFile(file, baseFileName); // 🆕 Passiamo il nome

        // 2. Imposta il percorso URL sul DTO
        requestDTO.setImageUrl(relativePath);

        // 3. Mappa il DTO in Entity
        Veicolo entity = VeicoloMapper.toEntity(requestDTO);

        // 4. Delega al metodo save
        return save(entity);
    }

    @Transactional
    public Veicolo save(Veicolo veicolo) {
        // --- 1. Validazioni ---
        if (veicolo == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        if (veicolo.getTarga() == null || veicolo.getTarga().isEmpty()) {
            throw new IllegalArgumentException("Il veicolo da inserire non può avere targa nulla o vuota");
        }
        if (veicolo.getCategoria() == null || veicolo.getCategoria().isEmpty()) {
            throw new IllegalArgumentException("La categoria non può essere nulla o vuota");
        }
        if (!categorieValide.contains(veicolo.getCategoria().toLowerCase().trim())) {
            throw new IllegalArgumentException("La categoria inserita non è tra quelle valide. Le valide sono: " + categorieValide);
        }
        if (veicolo.getTarga().length() != 7) {
            throw new IllegalArgumentException("La targa è troppo breve o troppo lunga");
        }
        if (!(veicolo.getTarga().matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))) {
            throw new IllegalArgumentException("Formato della targa non valido");
        }
        Date oggi = new Date();
        if (veicolo.getScadenzaAssicurazione().before(oggi)) {
            throw new IllegalArgumentException("Non può essere inserito un veicolo con assicurazione scaduta");
        }
        if (veicolo.getScadenzaRevisione().before(oggi)) {
            throw new IllegalArgumentException("Non può essere inserito un veicolo con revisione scaduta");
        }
        if (veicolo.getDataImmatricolazione().after(oggi)) {
            throw new IllegalArgumentException("Non può essere inserito un veicolo con data di immatricolazione futura");
        }

        // --- 2. Controlli di Sicurezza e Assegnazione Admin (Correzione del 422) ---
        if (!isAdmin()) {
            throw new SecurityException("Solo un amministratore può salvare veicoli");
        }

        String adminEmail = getAuthenticatedUsername();

        // Se l'Amministratore non è ancora assegnato (caso di nuovo veicolo da DTO), lo recuperiamo e lo assegniamo.
        if (veicolo.getAmministratore() == null) {
            Optional<Amministratore> amministratoreOptional = amministratoreService.findByEmail(adminEmail);

            // Assicurati che l'utente esista e sia un Amministratore
            if (amministratoreOptional.isEmpty()) {
                throw new SecurityException("Amministratore autenticato non trovato");
            }
            // Assegna l'entità Amministratore al veicolo
            veicolo.setAmministratore(amministratoreOptional.get());
        }

        // Controllo finale di competenza: l'email dell'admin del veicolo deve corrispondere all'admin autenticato
        if (!veicolo.getAmministratore().getEmail().equals(adminEmail)) {
            throw new SecurityException("Il veicolo deve essere assegnato all'amministratore autenticato");
        }

        return veicoloRepository.save(veicolo);
    }

    @Transactional
    public void deleteByTarga(String targa) {
        if (targa == null || targa.isEmpty()) {
            throw new IllegalArgumentException("La targa non può essere nulla o vuota");
        }
        if (!(targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))) {
            throw new IllegalArgumentException("Formato della targa non valido");
        }
        Optional<Veicolo> veicoloOpt = veicoloRepository.findById(targa);
        if (veicoloOpt.isEmpty()) {
            throw new IllegalArgumentException("Il veicolo con targa " + targa + " non è stato trovato");
        }

        if (!isAdmin()) {
            throw new SecurityException("Solo un amministratore può cancellare veicoli");
        }
        String adminEmail = getAuthenticatedUsername();
        if (veicoloOpt.get().getAmministratore() == null || !veicoloOpt.get().getAmministratore().getEmail().equals(adminEmail)) {
            throw new SecurityException("Non puoi eliminare un veicolo non di tua competenza");
        }

        veicoloRepository.deleteById(targa);
    }

    @Transactional
    public void deleteVeicoloConTutto(String targa) {
        if (targa == null || targa.isEmpty()) {
            throw new IllegalArgumentException("La targa non può essere nulla o vuota");
        }
        if (!targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$")) {
            throw new IllegalArgumentException("Formato della targa non valido");
        }

        Veicolo veicolo = veicoloRepository.findById(targa)
                .orElseThrow(() -> new IllegalArgumentException("Il veicolo con targa " + targa + " non è stato trovato"));

        // 1. Booking / Prenotazioni / Pagamenti
        List<Booking> bookingsVeicolo = bookingRepository.findBookingByVeicolo(veicolo);
        for (Booking booking : bookingsVeicolo) {
            Prenotazione prenotazione = booking.getPrenotazione();
            if (prenotazione != null) {
                // 1. Pagamento collegato
                Pagamento pagamento = pagamentoRepository.findByPrenotazione(prenotazione);
                if (pagamento != null) {
                    pagamentoRepository.delete(pagamento);
                }
                // 2. Booking collegato
                bookingRepository.delete(booking);
                // 3. Prenotazione collegata
                prenotazioneRepository.delete(prenotazione);
            } else {
                // Booking senza prenotazione (caso anomalo ma gestito)
                bookingRepository.delete(booking);
            }
        }

        // 2. Manutenzioni
        List<Manutenzione> manDaEliminare = manutenzioneRepository.findManutenzioneByVeicolo(veicolo);
        for (Manutenzione manutenzione : manDaEliminare) {
            manutenzioneRepository.delete(manutenzione);
        }

        // 3. Veicolo
        veicoloRepository.deleteById(targa);
    }


    // -------------------------------------------------------------------------
    // FILE UPLOAD UTILITY
    // -------------------------------------------------------------------------

    /**
     * @param file Il MultipartFile.
     * @param baseName Il nome base desiderato per il file (es. 'Modello').
     * @return Il percorso URL relativo (es: /images/Modello.png).
     */
    private String saveImageFile(MultipartFile file, String baseName) throws IOException {
        // Formatta il nome del file come richiesto: Modello.png
        String uniqueFilename = baseName + ".png";

        // Risolve il percorso di upload
        Path uploadPath = Paths.get(IMAGE_UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(uniqueFilename);

        // Copia il file nel percorso di destinazione (sovrascrive se esiste)
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Restituisce il percorso URL relativo (es: /images/Modello.png)
        return BASE_URL_PATH + uniqueFilename;
    }
}