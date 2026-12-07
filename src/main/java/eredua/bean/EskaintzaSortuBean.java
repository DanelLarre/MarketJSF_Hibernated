package eredua.bean;

import java.io.File;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import domain.Kategoria;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.faces.component.UIInput;
import jakarta.faces.event.ComponentSystemEvent;

@Named("eskaintzaSortuBean")
@RequestScoped
public class EskaintzaSortuBean {

	private String tituloa;
	private String deskripzioa;
	private float prezioa;
	private Date data;
	private String egoera;
	private transient Part argazkiaPart;

	@Inject
	private LoginBean loginBean;

	private Kategoria kategoria;
	private List<Kategoria> kategoriak;

	public Kategoria getKategoria() {
		return kategoria;
	}

	public void setKategoria(Kategoria kategoria) {
		this.kategoria = kategoria;
	}

	public List<Kategoria> getKategoriak() {
		if (kategoriak == null) {
			kategoriak = FacadeBean.getBusinessLogic().getAllKategoriak();
		}
		return kategoriak;
	}

	public String getTituloa() {
		return tituloa;
	}

	public void setTituloa(String tituloa) {
		this.tituloa = tituloa;
	}

	public String getDeskripzioa() {
		return deskripzioa;
	}

	public void setDeskripzioa(String deskripzioa) {
		this.deskripzioa = deskripzioa;
	}

	public float getPrezioa() {
		return prezioa;
	}

	public void setPrezioa(float prezioa) {
		this.prezioa = prezioa;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public String getEgoera() {
		return egoera;
	}

	public void setEgoera(String egoera) {
		this.egoera = egoera;
	}

	public Part getArgazkiaPart() {
		return argazkiaPart;
	}

	public void setArgazkiaPart(Part argazkiaPart) {
		this.argazkiaPart = argazkiaPart;
	}

	public void garbituArgazkia(ComponentSystemEvent event) {
		((UIInput) event.getComponent()).resetValue();
	}

	public String gordeEskaintza() {
		FacesContext context = FacesContext.getCurrentInstance();

		if (loginBean == null || loginBean.getCurrentUser() == null) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Errorea: Saioa hasi behar duzu eskaintza sortzeko.", null));
			return null;
		}

		if (this.tituloa == null || this.tituloa.trim().isEmpty() || this.deskripzioa == null
				|| this.deskripzioa.trim().isEmpty() || this.data == null || this.egoera == null
				|| this.egoera.trim().isEmpty() || this.kategoria == null) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Datu guztiak bete behar dira.", null));
			return null;
		}

		if (this.prezioa <= 0) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Errorea: Prezioak 0 baino handiagoa izan behar du.", null));
			return null;
		}

		if (this.argazkiaPart == null || this.argazkiaPart.getSize() == 0) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Irudi bat aukeratu behar duzu.", null));
			return null;
		}

		try {
			BLFacade facade = FacadeBean.getBusinessLogic();

			int egoeraInt = 1;
			if (this.egoera != null) {
				switch (this.egoera) {
				case "Berria":
					egoeraInt = 1;
					break;
				case "OsoOna":
					egoeraInt = 2;
					break;
				case "Egokia":
					egoeraInt = 3;
					break;
				case "OsoZahara":
					egoeraInt = 4;
					break;
				}
			}

			String sellerEmail = loginBean.getCurrentUser().getEmail();

			File argazkiaFile = null;
			if (this.argazkiaPart != null && this.argazkiaPart.getSize() > 0) {
				argazkiaFile = File.createTempFile("eskaintza_", ".jpg");
				try (java.io.InputStream input = argazkiaPart.getInputStream()) {
					java.nio.file.Files.copy(input, argazkiaFile.toPath(),
							java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				}
			}

			Sale sale = facade.createSale(tituloa, deskripzioa, egoeraInt, prezioa, data, sellerEmail, argazkiaFile,
					kategoria);

			System.out.println("Eskaintza ondo gorde da base datuetan.");
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza ondo sortu da.", null));

			this.tituloa = null;
			this.deskripzioa = null;
			this.prezioa = 0;
			this.data = null;
			this.kategoria = null;
			this.argazkiaPart = null;

			return null;

		} catch (exceptions.ParamNullException e) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Datu guztiak bete behar dira.", null));
		} catch (exceptions.MustBeLaterThanTodayException e) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Errorea: Data gaurkoa baino beranduagokoa izan behar da.", null));
		} catch (exceptions.SaleAlreadyExistException e) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Eskaintza hori existitzen da jada.", null));
		} catch (Exception e) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Errorea: " + e.getMessage(), null));
		}
		return null;
	}
}
