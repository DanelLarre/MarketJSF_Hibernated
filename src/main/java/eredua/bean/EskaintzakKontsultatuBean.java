package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import domain.Kategoria;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.awt.Image;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

@Named("eskaintzakKontsultatuBean")
@SessionScoped
public class EskaintzakKontsultatuBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String bilaketa;
	private Date data;
	private List<Sale> eskaintzak = new ArrayList<>();
	private Sale aukeratutakoEskaintza;
	private String irudiaBase64;
	private Kategoria kategoria;
	private List<Kategoria> kategoriak;

	public EskaintzakKontsultatuBean() {
	}

	public void bilatuEskaintzak() {
		FacesContext context = FacesContext.getCurrentInstance();
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();

			String testua = (this.bilaketa == null) ? "" : this.bilaketa;
			this.eskaintzak = facade.getPublishedSales(testua, new Date(), kategoria);

			if (this.eskaintzak == null || this.eskaintzak.isEmpty()) {
				this.eskaintzak = new ArrayList<>();
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Ez da eskaintzarik aurkitu.", null));
			}
		} catch (Exception e) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Errorea eskaintzak kontsultatzean: " + e.getMessage(), null));
		}
	}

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

	public String getBilaketa() {
		return bilaketa;
	}

	public void setBilaketa(String bilaketa) {
		this.bilaketa = bilaketa;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}

	public String getEgoeraTestua() {
		if (aukeratutakoEskaintza == null)
			return "";
		switch (aukeratutakoEskaintza.getStatus()) {
		case 1:
			return "Berria";
		case 2:
			return "Oso ona";
		case 3:
			return "Egokia";
		case 4:
			return "Oso zaharra";
		default:
			return "Ezezaguna";
		}
	}

	public String ikusiXehetasunak(Sale sale) {
		this.aukeratutakoEskaintza = sale;
		this.irudiaBase64 = kargatuIrudiaBase64(sale);
		return "EskaintzaXehetasunak";
	}

	private String kargatuIrudiaBase64(Sale sale) {
		if (sale == null || sale.getFile() == null) {
			return null;
		}
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			Image img = facade.downloadImage(sale.getFile());
			if (img == null) {
				return null;
			}

			int w = img.getWidth(null);
			int h = img.getHeight(null);
			int maxW = 300;
			if (w > maxW) {
				h = (h * maxW) / w;
				w = maxW;
			}

			BufferedImage resized = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = resized.createGraphics();
			g.setColor(Color.WHITE);
			g.fillRect(0, 0, w, h);
			g.drawImage(img, 0, 0, w, h, null);
			g.dispose();

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(resized, "jpg", baos);
			return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public String getIrudiaBase64() {
		return irudiaBase64;
	}
}
