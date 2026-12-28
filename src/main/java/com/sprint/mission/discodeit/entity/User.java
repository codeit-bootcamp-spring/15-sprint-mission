package com.sprint.mission.discodeit.entity;


import com.sprint.mission.discodeit.entity.base.BaseUpdatableEntity;
import jakarta.persistence.*;
import lombok.Getter;


@Table(name = "users")
@Entity
@Getter
public class User extends BaseUpdatableEntity {

    @Column(nullable = false,unique = true,length = 100)
    private String email;

    @Column(nullable = false,length = 60)
    private String password;

    @Column(nullable = false, unique = true,length = 50)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id",unique = true)
    private BinaryContent profile;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private UserStatus status;


    protected User(){}

    public User(String email, String password, String username, BinaryContent profile) {
        super();
        this.email=email;
        this.password=password;
        this.username = username;
        this.profile=profile;
    }

    public void update(String email, String password, String name , BinaryContent profile) {

        this.email=email;
        this.password=password;
        this.username =name;
        this.profile=profile;
    }
    public void updateRole(Role role) {
        this.role = java.util.Objects.requireNonNull(role);
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }
}

