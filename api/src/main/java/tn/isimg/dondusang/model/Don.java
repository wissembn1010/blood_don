package tn.isimg.dondusang.model;

import java.time.LocalDate;

/**
 * Ressource secondaire : un don de sang effectué par un donneur (ex. lors d'une collecte à l'ISIMG).
 */
public class Don {

    private Long id;
    private Long donneurId;
    private LocalDate dateDon;
    private Integer volumeMl;
    private String lieu;
    private String remarque;

    public Don() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonneurId() { return donneurId; }
    public void setDonneurId(Long donneurId) { this.donneurId = donneurId; }

    public LocalDate getDateDon() { return dateDon; }
    public void setDateDon(LocalDate dateDon) { this.dateDon = dateDon; }

    public Integer getVolumeMl() { return volumeMl; }
    public void setVolumeMl(Integer volumeMl) { this.volumeMl = volumeMl; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }
}
