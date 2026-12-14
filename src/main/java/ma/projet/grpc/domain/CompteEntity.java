package ma.projet.grpc.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CompteEntity {
    @Id
    private String id;
    private float solde;
    private String dateCreation;
    private String type;

    protected CompteEntity() {}

    public CompteEntity(String id, float solde, String dateCreation, String type) {
        this.id = id;
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }

    public String getId() { return id; }
    public float getSolde() { return solde; }
    public String getDateCreation() { return dateCreation; }
    public String getType() { return type; }
    public void update(float solde, String dateCreation, String type) {
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }
}
