package uz.urspi.newurspi.sitesettings;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.urspi.newurspi.permissions.Permissions;
import uz.urspi.newurspi.permissions.PermissionsRepository;
import uz.urspi.newurspi.roles.Role;
import uz.urspi.newurspi.roles.RoleNames;
import uz.urspi.newurspi.roles.RoleRepository;
import uz.urspi.newurspi.utils.Resource;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RoleDataLoader ADMIN rolini faqat yo'q bo'lsa yaratadi, mavjud ADMIN ga yangi permissionlar tushmaydi.
 * Shu sababli SITE_SETTING_* permissionlarini ADMIN ga qo'shib qo'yadi (idempotent).
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(3)
public class SiteSettingDataLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionsRepository permissionsRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Role admin = roleRepository.findByName(RoleNames.ADMIN).orElse(null);
        if (admin == null) {
            return;
        }

        Set<Permissions> siteSettingPermissions = permissionsRepository.findAll().stream()
                .filter(p -> p.getResource() == Resource.SITE_SETTING)
                .collect(Collectors.toSet());

        if (admin.getPermissions() == null) {
            admin.setPermissions(new HashSet<>());
        }

        if (admin.getPermissions().addAll(siteSettingPermissions)) {
            roleRepository.save(admin);
            log.info("{} role granted site setting permissions", RoleNames.ADMIN);
        }
    }
}
