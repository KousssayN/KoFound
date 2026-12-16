package com.lostfound.platform.entity;

import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor

public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique =true, nullable = false)
    private String name; //"STUDENT", "STAFF", "ADMIN"
    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
        name="role_permission",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns=@JoinColumn(name="permission_id")
    )
    private List<Permission> permissions=new ArrayList<>();
}
