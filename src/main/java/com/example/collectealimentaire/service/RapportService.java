package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class RapportService {

    @Autowired
    private RapportRepository rapportRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private CollecteRepository collecteRepository;

    @Autowired
    private DistributionRepository distributionRepository;

    // ─────────────────────────────────────────────
    //  GÉNÉRER UN RAPPORT (sauvegarde en base)
    // ─────────────────────────────────────────────
    public Rapport generer(int idAdministrateur, Date periodeDebut,
                           Date periodeFin, String typeRapport) {
        Administrateur administrateur = administrateurRepository.findById(idAdministrateur)
                .orElseThrow(() -> new RuntimeException("Administrateur non trouvé avec id : " + idAdministrateur));

        String contenu = buildContenu(periodeDebut, periodeFin);

        Rapport rapport = new Rapport();
        rapport.setAdministrateur(administrateur);
        rapport.setPeriodeDebut(periodeDebut);
        rapport.setPeriodeFin(periodeFin);
        rapport.setContenu(contenu);
        rapport.setDateGeneration(new Date());
        rapport.setTypeRapport(typeRapport.toUpperCase());

        return rapportRepository.save(rapport);
    }

    // ─────────────────────────────────────────────
    //  GÉNÉRER UN VRAI FICHIER PDF (iText 5)
    // ─────────────────────────────────────────────
    public byte[] genererPDF(int idAdministrateur, Date periodeDebut, Date periodeFin) throws Exception {
        // 1. Sauvegarder d'abord en base pour l'historique
        generer(idAdministrateur, periodeDebut, periodeFin, "PDF");

        // 2. Calcul des stats
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        long totalDons = donRepository.findAll().stream()
                .filter(d -> d.getDatePublication() != null
                        && !d.getDatePublication().before(periodeDebut)
                        && !d.getDatePublication().after(periodeFin))
                .count();

        double totalCollecteKg = collecteRepository.findAll().stream()
                .filter(c -> c.getDateReelle() != null
                        && !c.getDateReelle().before(periodeDebut)
                        && !c.getDateReelle().after(periodeFin)
                        && c.getDon() != null)
                .mapToDouble(c -> c.getDon().getQuantiteKg())
                .sum();

        double totalDistribueKg = distributionRepository.findAll().stream()
                .filter(d -> d.getDateDistribution() != null
                        && !d.getDateDistribution().before(periodeDebut)
                        && !d.getDateDistribution().after(periodeFin))
                .mapToDouble(Distribution::getQuantiteDistribueeKg)
                .sum();

        // 3. Génération iText PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 50, 50, 60, 60);
        PdfWriter.getInstance(document, baos);
        document.open();

        // ── Couleurs EMSI ──
        BaseColor vert = new BaseColor(34, 139, 34);
        BaseColor grisClair = new BaseColor(245, 245, 245);

        // ── Logo/En-tête ──
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, vert);
        Font subtitleFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.GRAY);
        Font sectionFont = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, vert);
        Font bodyFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.DARK_GRAY);
        Font boldBody = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.DARK_GRAY);

        Paragraph header = new Paragraph("NT3AWNOU EMSI", titleFont);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        Paragraph subheader = new Paragraph("Rapport de collecte alimentaire", subtitleFont);
        subheader.setAlignment(Element.ALIGN_CENTER);
        subheader.setSpacingAfter(20f);
        document.add(subheader);

        // Ligne séparatrice
        LineSeparator separator = new LineSeparator(1f, 100f, vert, Element.ALIGN_CENTER, -2f);
        document.add(new Chunk(separator));
        document.add(Chunk.NEWLINE);

        // ── Période ──
        Paragraph periodeTitle = new Paragraph("📅 Période analysée", sectionFont);
        periodeTitle.setSpacingBefore(15f);
        periodeTitle.setSpacingAfter(8f);
        document.add(periodeTitle);

        PdfPTable periodeTable = new PdfPTable(2);
        periodeTable.setWidthPercentage(60f);
        periodeTable.setHorizontalAlignment(Element.ALIGN_LEFT);
        addTableCell(periodeTable, "Début", boldBody, grisClair);
        addTableCell(periodeTable, sdf.format(periodeDebut), bodyFont, BaseColor.WHITE);
        addTableCell(periodeTable, "Fin", boldBody, grisClair);
        addTableCell(periodeTable, sdf.format(periodeFin), bodyFont, BaseColor.WHITE);
        document.add(periodeTable);

        // ── Statistiques ──
        Paragraph statsTitle = new Paragraph("📊 Statistiques", sectionFont);
        statsTitle.setSpacingBefore(20f);
        statsTitle.setSpacingAfter(8f);
        document.add(statsTitle);

        PdfPTable statsTable = new PdfPTable(2);
        statsTable.setWidthPercentage(80f);
        statsTable.setHorizontalAlignment(Element.ALIGN_LEFT);
        statsTable.setWidths(new float[]{2f, 1f});

        addTableCell(statsTable, "Total dons publiés", boldBody, grisClair);
        addTableCell(statsTable, String.valueOf(totalDons), bodyFont, BaseColor.WHITE);

        addTableCell(statsTable, "Total collecté", boldBody, grisClair);
        addTableCell(statsTable, String.format("%.2f kg", totalCollecteKg), bodyFont, BaseColor.WHITE);

        addTableCell(statsTable, "Total distribué", boldBody, grisClair);
        addTableCell(statsTable, String.format("%.2f kg", totalDistribueKg), bodyFont, BaseColor.WHITE);
        document.add(statsTable);

        // ── Pied de page ──
        document.add(Chunk.NEWLINE);
        document.add(new Chunk(separator));
        Paragraph footer = new Paragraph(
                "Généré le " + sdf.format(new Date()) + " — EMSI Collecte Alimentaire",
                new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC, BaseColor.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(8f);
        document.add(footer);

        document.close();
        return baos.toByteArray();
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRE TABLEAU
    // ─────────────────────────────────────────────
    private void addTableCell(PdfPTable table, String text, Font font, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(8f);
        cell.setBorderColor(new BaseColor(220, 220, 220));
        table.addCell(cell);
    }

    private String buildContenu(Date periodeDebut, Date periodeFin) {
        long totalDons = donRepository.findAll().stream()
                .filter(d -> d.getDatePublication() != null
                        && !d.getDatePublication().before(periodeDebut)
                        && !d.getDatePublication().after(periodeFin))
                .count();

        double totalCollecteKg = collecteRepository.findAll().stream()
                .filter(c -> c.getDateReelle() != null
                        && !c.getDateReelle().before(periodeDebut)
                        && !c.getDateReelle().after(periodeFin)
                        && c.getDon() != null)
                .mapToDouble(c -> c.getDon().getQuantiteKg())
                .sum();

        double totalDistribueKg = distributionRepository.findAll().stream()
                .filter(d -> d.getDateDistribution() != null
                        && !d.getDateDistribution().before(periodeDebut)
                        && !d.getDateDistribution().after(periodeFin))
                .mapToDouble(Distribution::getQuantiteDistribueeKg)
                .sum();

        return String.format(
                "Période : %s → %s\n" +
                "Total dons publiés : %d\n" +
                "Total collecté : %.2f kg\n" +
                "Total distribué : %.2f kg",
                periodeDebut, periodeFin, totalDons, totalCollecteKg, totalDistribueKg);
    }

    // ─────────────────────────────────────────────
    //  CRUD
    // ─────────────────────────────────────────────
    public Rapport recupererParId(int id) {
        return rapportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rapport non trouvé avec id : " + id));
    }

    public List<Rapport> recupererParAdministrateur(int idAdministrateur) {
        return rapportRepository.findByAdministrateur_IdUtilisateur(idAdministrateur);
    }

    public List<Rapport> recupererParType(String typeRapport) {
        return rapportRepository.findByTypeRapport(typeRapport);
    }

    public List<Rapport> recupererTous() {
        return rapportRepository.findAll();
    }

    public void supprimer(int id) {
        rapportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rapport non trouvé avec id : " + id));
        rapportRepository.deleteById(id);
    }
}
