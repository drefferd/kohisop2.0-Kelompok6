import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DatabaseMember {
    private List<Member> daftarMember;

    public DatabaseMember() {
        daftarMember = new ArrayList<>();
    }

    public void tambahMember(Member member) {
        daftarMember.add(member);
    }

    public Member cariMember(String kodeMember) {
        for (Member m : daftarMember) {
            if (m.getKodeMember().equalsIgnoreCase(kodeMember)) {
                return m;
            }
        }
        return null;
    }

    public String buatKodeMember() {
        String chars = "ABCDEF0123456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        while (sb.length() < 6) { 
            int index = (int) (rnd.nextFloat() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }
}