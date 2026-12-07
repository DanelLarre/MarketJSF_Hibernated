package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import domain.Kategoria;
import domain.Sale;
import domain.Seller;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * It implements the business logic as a web service.
 */
public class BLFacadeImplementation implements BLFacade {
	private static final int baseSize = 160;

	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager = da;
	}

	/**
	 * {@inheritDoc}
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file, Kategoria kategoria)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		dbManager.open();
		Sale product = dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file, kategoria);
		dbManager.close();
		return product;
	};

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc) {
		dbManager.open();
		List<Sale> rides = dbManager.getSales(desc);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		dbManager.open();
		List<Sale> rides = dbManager.getPublishedSales(desc, pubDate);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	public void close() {
		HibernateDataAccess dB4oManager = new HibernateDataAccess();
		dB4oManager.close();

	}

	/**
	 * {@inheritDoc}
	 */
	public void initializeBD() {
		dbManager.open();
		dbManager.initializeDB();
		dbManager.close();
	}

	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	public Seller login(String email, String password) {
		dbManager.open();
		Seller seller = dbManager.login(email, password);
		dbManager.close();
		return seller;
	}

	public Seller register(String email, String name, String userName, String password) {
		dbManager.open();
		Seller seller = dbManager.register(email, name, userName, password);
		dbManager.close();
		return seller;
	}

	public List<Kategoria> getAllKategoriak() {
		dbManager.open();
		List<Kategoria> kategoriak = dbManager.getAllKategoriak();
		dbManager.close();
		return kategoriak;
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate, Kategoria kategoria) {
		dbManager.open();
		List<Sale> sales = dbManager.getPublishedSales(desc, pubDate, kategoria);
		dbManager.close();
		return sales;
	}

}
