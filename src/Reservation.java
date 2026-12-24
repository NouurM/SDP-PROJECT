/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.Objects;

/**
 *
 * @author nouur_mohaamed
 */
public class Reservation {
    private String memberId;
    private String materialId;
    public Reservation(String memberId,String materialId){
        this.materialId=materialId;
        this.memberId=memberId;
    }
    public  String getMemberId(){
        return memberId;
    }
    public  String getMaterialId(){
        return materialId;
    }
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;

    if (!(obj instanceof Reservation))
        return false;
    String memberId_other=((Reservation)obj).getMemberId();
    String materialId_other=((Reservation)obj).getMaterialId();
    return (this.memberId.equals(memberId_other)&&this.materialId.equals(materialId_other));
}

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 71 * hash + Objects.hashCode(this.memberId);
        hash = 71 * hash + Objects.hashCode(this.materialId);
        return hash;
    }
}
