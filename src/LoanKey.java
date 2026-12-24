/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.Objects;

public class LoanKey {
  private String memberId;
private String materialId;
public LoanKey(String memberId,String materialId){
    this.materialId=materialId;
    this.memberId=memberId;
}

    // Added: without equals and hashCode two keys for the same loan never match in a HashMap,
    // so isInActiveLoans would always be false and nothing could be returned.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof LoanKey)) return false;
        LoanKey other = (LoanKey) obj;
        return memberId.equals(other.memberId) && materialId.equals(other.materialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, materialId);
    }
}
