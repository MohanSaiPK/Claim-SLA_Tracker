package com.example.beans;

import com.example.dao.ClaimDAO;
import com.example.model.Claim;
import com.example.model.ClaimUpdate;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.PrimeFaces;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@ManagedBean(name = "claimBean")
@ViewScoped
public class ClaimBean implements Serializable {
        private static final long serialVersionUID = 1L;
    private final ClaimDAO claimDAO = new ClaimDAO();

    private Claim claim = new Claim();
    private List<Claim> claimList;
    private List<ClaimUpdate> timeline;

    private int selectedClaimId;
    private String closeReport;
    private BigDecimal compensationAmount;

    private boolean detailsLoaded = false;

    @PostConstruct
    public void init() {
        loadClaims();
    }

    /* ================= CLOSE CLAIM ================= */

    public void closeClaim() {
        try {
            claimDAO.closeClaim(
                selectedClaimId,
                closeReport,
                compensationAmount,
                "Agent"
            );

            loadClaimDetails(selectedClaimId);

            closeReport = null;
            compensationAmount = null;

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Claim Closed",
                    "Claim closed successfully")
            );

            // Inform the client that close succeeded so the dialog can be hidden via JS
            PrimeFaces.current().ajax().addCallbackParam("closed", true);

        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "Failed to close claim")
            );
            PrimeFaces.current().ajax().addCallbackParam("closed", false);
        }
    }

    /* ================= LOADERS ================= */

    public void loadClaims() {
        claimList = claimDAO.getClaimDashboard();
    }

    public void loadClaimDetailsOnce(int claimId) {
        if (!detailsLoaded) {
            detailsLoaded = true;
            loadClaimDetails(claimId);
        }
    }

    public void loadClaimDetails(int claimId) {
        this.selectedClaimId = claimId;
        claimDAO.markClaimAsOpenIfNew(claimId);
        this.claim = claimDAO.getClaimDetails(claimId);
        this.timeline = claimDAO.getClaimTimeline(claimId);
    }

    /* ================= STATUS UPDATE ================= */

    public void updateClaimStatus(String newStatus) {
        claimDAO.updateClaimStatus(selectedClaimId, newStatus, "SystemUser");
        loadClaimDetails(selectedClaimId);
    }

    /* ================= ADD / EDIT / DELETE ================= */

    public void addClaim() {
        System.out.println("=== ADD CLAIM CALLED ===");
        System.out.println("Policy Number: " + claim.getPolicyNumber());
        System.out.println("Customer Name: " + claim.getCustomerName());
        System.out.println("Claim Type: " + claim.getClaimType());
        System.out.println("Claim Amount: " + claim.getClaimAmount());
        System.out.println("Agent ID: " + claim.getAssignedAgentId());
        
        try {
            claimDAO.addClaim(claim);
            System.out.println("=== CLAIM ADDED SUCCESSFULLY ===");
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Claim added successfully"));
            claim = new Claim();
            loadClaims();
        } catch (Exception e) {
            System.out.println("=== ERROR ADDING CLAIM ===");
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to add claim: " + e.getMessage()));
        }
    }

    public void onRowEdit(org.primefaces.event.RowEditEvent event) {
        Claim editedClaim = (Claim) event.getObject();
        claimDAO.updateClaim(editedClaim);
        loadClaims();
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Claim Updated", 
            "Claim ID " + editedClaim.getClaimId() + " updated"));
    }

    private Claim selectedForDelete;

    public void prepareDelete(Claim claim) {
        this.selectedForDelete = claim;
    }

    public void confirmDelete() {
        if (selectedForDelete != null) {
            claimDAO.deleteClaim(selectedForDelete.getClaimId());
            loadClaims();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Claim Deleted", 
                "Claim ID: " + selectedForDelete.getClaimId()));
            selectedForDelete = null;
        }
    }

    /* ================= GETTERS / SETTERS ================= */

    public Claim getClaim() { return claim; }
    public List<Claim> getClaimList() { return claimDAO.getClaimDashboard(); }
    public List<ClaimUpdate> getTimeline() { return timeline; }

    public int getSelectedClaimId() { return selectedClaimId; }
    public void setSelectedClaimId(int selectedClaimId) { this.selectedClaimId = selectedClaimId; }

    public String getCloseReport() { return closeReport; }
    public void setCloseReport(String closeReport) { this.closeReport = closeReport; }

    public BigDecimal getCompensationAmount() { return compensationAmount; }
    public void setCompensationAmount(BigDecimal compensationAmount) {
        this.compensationAmount = compensationAmount;
    }
}
