package com.bragboard.config;

import com.bragboard.entity.Comment;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Reaction;
import com.bragboard.entity.Shoutout;
import com.bragboard.repository.CommentRepository;
import com.bragboard.repository.ProfileRepository;
import com.bragboard.repository.ReactionRepository;
import com.bragboard.repository.ShoutoutRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataInitializer implements CommandLineRunner {
    private final ProfileRepository profiles;
    private final ShoutoutRepository shoutouts;
    private final CommentRepository comments;
    private final ReactionRepository reactions;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(ProfileRepository profiles, ShoutoutRepository shoutouts,
            CommentRepository comments, ReactionRepository reactions, PasswordEncoder passwordEncoder) {
        this.profiles = profiles;
        this.shoutouts = shoutouts;
        this.comments = comments;
        this.reactions = reactions;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (profiles.count() > 0) {
            return;
        }

        String demoPasswordHash = passwordEncoder.encode("BragBoard123!");
        List<Profile> sampleProfiles = List.of(
                profile("11111111-1111-4111-8111-111111111111", "Maya Chen", "maya.chen@bragboard.co", "Engineering", "employee", demoPasswordHash),
                profile("22222222-2222-4222-8222-222222222222", "Jordan Brooks", "jordan.brooks@bragboard.co", "Marketing", "employee", demoPasswordHash),
                profile("33333333-3333-4333-8333-333333333333", "Priya Shah", "priya.shah@bragboard.co", "Human Resources", "employee", demoPasswordHash),
                profile("44444444-4444-4444-8444-444444444444", "Alex Rivera", "alex.rivera@bragboard.co", "IT", "employee", demoPasswordHash),
                profile("55555555-5555-4555-8555-555555555555", "Taylor Morgan", "taylor.morgan@bragboard.co", "People Ops", "admin", demoPasswordHash));
        sampleProfiles = profiles.saveAll(sampleProfiles);
        Map<String, Profile> people = sampleProfiles.stream()
                .collect(Collectors.toMap(Profile::getEmail, Function.identity()));

        List<Shoutout> sampleShoutouts = List.of(
                new Shoutout(people.get("jordan.brooks@bragboard.co"),
                        "Jordan, your launch narrative turned a complicated product story into something the whole company could champion. The campaign is already bringing in thoughtful conversations.",
                        Set.of(people.get("priya.shah@bragboard.co"), people.get("taylor.morgan@bragboard.co"))),
                new Shoutout(people.get("priya.shah@bragboard.co"),
                        "Huge appreciation for the calm, thorough way you handled the Atlas migration. You made a high-stakes week feel completely manageable for everyone involved.",
                        Set.of(people.get("alex.rivera@bragboard.co"), people.get("maya.chen@bragboard.co"))),
                new Shoutout(people.get("maya.chen@bragboard.co"),
                        "Thank you for bringing so much care to the onboarding refresh. The new experience is clearer, warmer, and already helping new teammates feel at home.",
                        Set.of(people.get("priya.shah@bragboard.co"))),
                new Shoutout(people.get("alex.rivera@bragboard.co"),
                        "Maya and Priya, your partnership on the incident review was exceptional. You found the signal, shared the context, and left the system stronger than you found it.",
                        Set.of(people.get("maya.chen@bragboard.co"), people.get("priya.shah@bragboard.co"))));
        shoutouts.saveAll(sampleShoutouts);

        Shoutout launch = sampleShoutouts.get(0);
        Shoutout migration = sampleShoutouts.get(1);
        Shoutout onboarding = sampleShoutouts.get(2);
        Comment launchComment = comments.save(new Comment(launch, people.get("maya.chen@bragboard.co"), null,
                "The clarity in that story made the launch review so much easier. Brilliant work."));
        comments.save(new Comment(launch, people.get("priya.shah@bragboard.co"), launchComment,
                "Seconding this. You kept the whole launch team moving."));
        comments.save(new Comment(migration, people.get("jordan.brooks@bragboard.co"), null,
                "You kept every handoff moving when it mattered most."));
        comments.save(new Comment(onboarding, people.get("taylor.morgan@bragboard.co"), null,
                "This feels like the welcome we want every new teammate to receive."));

        reactions.saveAll(List.of(
                new Reaction(launch, people.get("maya.chen@bragboard.co"), "star"),
                new Reaction(launch, people.get("priya.shah@bragboard.co"), "clap"),
                new Reaction(launch, people.get("taylor.morgan@bragboard.co"), "like"),
                new Reaction(migration, people.get("jordan.brooks@bragboard.co"), "clap"),
                new Reaction(migration, people.get("maya.chen@bragboard.co"), "star"),
                new Reaction(onboarding, people.get("taylor.morgan@bragboard.co"), "star")));
    }

    private Profile profile(String id, String name, String email, String department, String role, String passwordHash) {
        return new Profile(UUID.fromString(id), name, email, department, role, Instant.now(), passwordHash);
    }
}
