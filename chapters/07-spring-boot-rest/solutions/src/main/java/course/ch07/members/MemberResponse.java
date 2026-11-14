package course.ch07.members;

import java.time.LocalDate;

/** ЭТАЛОН к уроку 3, шаг 1. То, что клиент видит о читателе. */
public record MemberResponse(Long id, String name, String email, LocalDate registeredOn) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.id(), member.name(), member.email(), member.registeredOn());
    }
}
