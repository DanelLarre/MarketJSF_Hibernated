package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import configuration.UtilDate;
import domain.Kategoria;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class HibernateDataAccess {
	private static EntityManagerFactory emf = Persistence.createEntityManagerFactory("MarketPU");
	private EntityManager db;
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		open();
		initializeDB();
		close();
	}

	public HibernateDataAccess(EntityManager db) {
		this.db = db;
	}

	public void open() {
		db = emf.createEntityManager();
		System.out.println("HibernateDataAccess opened");
	}

	public void close() {
		if (db != null && db.isOpen()) {
			db.close();
		}
		System.out.println("HibernateDataAccess closed");
	}

	public void initializeDB() {

		// 1. Kategoriak hasieratu
		Kategoria katElektronika = null;
		Kategoria katKirola = null;
		Kategoria katBesteak = null;

		Long katCount = db.createQuery("SELECT COUNT(k) FROM Kategoria k", Long.class).getSingleResult();
		if (katCount == 0) {
			db.getTransaction().begin();
			try {
				katElektronika = new Kategoria("Elektronika");
				katKirola = new Kategoria("Kirola");
				Kategoria katLiburuak = new Kategoria("Liburuak");
				Kategoria katArropa = new Kategoria("Arropa");
				katBesteak = new Kategoria("Besteak");

				db.persist(katElektronika);
				db.persist(katKirola);
				db.persist(katLiburuak);
				db.persist(katArropa);
				db.persist(katBesteak);

				db.getTransaction().commit();
				System.out.println("Kategoriak initialized");
			} catch (Exception e) {
				if (db.getTransaction().isActive()) {
					db.getTransaction().rollback();
				}
				e.printStackTrace();
			}
		}

		if (db.find(Seller.class, "seller1@gmail.com") != null) {
			System.out.println("Db already initialized");
			return;
		}

		db.getTransaction().begin();
		try {
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "Aitor", "123");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", "Seller2", "123");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", "Seller3", "123");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null, katKirola);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null, katKirola);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null, katElektronika);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null, katElektronika);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null, katElektronika);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null,
					katKirola);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null, katKirola);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null, katBesteak);

			db.persist(seller1);
			db.persist(seller2);
			db.persist(seller3);

			db.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file, Kategoria kategoria)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale=> title= " + title + " seller=" + sellerEmail);
		if (title == null || description == null || pubDate == null || sellerEmail == null) {
			throw new ParamNullException("Datu guztiak bete behar dira.");
		}
		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException("Data gaurkoa baino beranduagokoa izan behar da.");
		}

		db.getTransaction().begin();
		try {
			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller == null) {
				db.getTransaction().rollback();
				return null;
			}
			if (seller.doesSaleExists(title)) {
				db.getTransaction().rollback();
				throw new SaleAlreadyExistException("Eskaintza hori existitzen da jada.");
			}

			Kategoria katDB = null;
			if (kategoria != null && kategoria.getId() != null) {
				katDB = db.find(Kategoria.class, kategoria.getId());
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file, katDB);
			db.persist(sale);

			db.getTransaction().commit();
			System.out.println("sale stored " + sale + " " + seller);

			return sale;
		} catch (SaleAlreadyExistException e) {
			throw e;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		}
	}

	public Seller login(String email, String password) {
		System.out.println(">> HibernateDataAccess: login => email=" + email);
		Seller seller = db.find(Seller.class, email);
		if (seller != null && seller.getPassword() != null && seller.getPassword().equals(password)) {
			return seller;
		}
		return null;
	}

	public Seller register(String email, String name, String userName, String password) {
		System.out.println(">> HibernateDataAccess: register => email=" + email);

		if (db.find(Seller.class, email) != null) {
			return null;
		}

		db.getTransaction().begin();
		Seller seller = new Seller(email, name, userName, password);
		db.persist(seller);
		db.getTransaction().commit();

		return seller;

	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales=> from= " + desc);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
		query.setParameter("desc", "%" + desc + "%");
		return query.getResultList();
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales=> from= " + desc);
		TypedQuery<Sale> query = db
				.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
		query.setParameter("desc", "%" + desc + "%");
		query.setParameter("pubDate", pubDate);
		return query.getResultList();
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate, Kategoria kategoria) {
		if (kategoria == null || kategoria.getId() == null) {
			return getPublishedSales(desc, pubDate);
		}
		System.out.println(
				">> HibernateDataAccess: getPublishedSales=> from= " + desc + " kategoria=" + kategoria.getIzena());
		TypedQuery<Sale> query = db.createQuery(
				"SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate AND s.kategoria.id = :katId",
				Sale.class);
		query.setParameter("desc", "%" + desc + "%");
		query.setParameter("pubDate", pubDate);
		query.setParameter("katId", kategoria.getId());
		return query.getResultList();
	}

	public List<Kategoria> getAllKategoriak() {
		System.out.println(">> HibernateDataAccess: getAllKategoriak");
		TypedQuery<Kategoria> query = db.createQuery("SELECT k FROM Kategoria k", Kategoria.class);
		return query.getResultList();
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale " + originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}
}