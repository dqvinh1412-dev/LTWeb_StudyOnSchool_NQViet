package murach.business;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
@Immutable
@Subselect("select email, first_name, last_name from (values "
        + "('do.vinh@example.com', 'Vinh', 'Do'), "
        + "('nguyen.viet@example.com', 'Viet', 'Nguyen')"
        + ") as chapter13_examples(email, first_name, last_name)")
public class DemoSubscriber {
    @Id
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    protected DemoSubscriber() {
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
