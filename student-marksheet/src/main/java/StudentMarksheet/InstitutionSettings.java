package StudentMarksheet;

import jakarta.persistence.*;

@Entity
@Table(name = "institution_settings")
public class InstitutionSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "institution_name", nullable = false)
    private String institutionName;

    public InstitutionSettings() {
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
    this.id = id;
}

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }
}