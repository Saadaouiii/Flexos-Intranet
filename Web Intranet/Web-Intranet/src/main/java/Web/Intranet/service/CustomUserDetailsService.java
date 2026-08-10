package Web.Intranet.service;

import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.UtilisateurRepository;



import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;
    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository){
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)throws UsernameNotFoundException {
        Utilisateur user = utilisateurRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + email));
        String[] roles =user.getRoles().stream().map(role -> role.getNom()).toArray(String[]::new);
        System.out.print("DebUG - UTILISATEURT : "+ user.getEmail()+ " | Roles trouves : " + roles.length);
        for(String  r : roles){
            System.out.print("DEBUG - ROLE :["+r+"]");
        }
        return User.withUsername(user.getEmail()).password(user.getMotDePasse()).roles(roles).build();
    }
    
}
