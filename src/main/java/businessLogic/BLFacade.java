package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Kategoria;
import domain.Sale;
import domain.Seller;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;

/**
 * Interface that specifies the business logic.
 */
public interface BLFacade {

	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title           of the product
	 * @param description     of the product
	 * @param status
	 * @param selling         price
	 * @param category        of a product
	 * @param publicationDate
	 * @return Sale
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file, Kategoria kategoria)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	/**
	 * This method retrieves the products that contain desc
	 * 
	 * @param desc the text to search
	 * @return collection of sales that contain desc
	 */
	public List<Sale> getSales(String desc);

	/**
	 * * This method retrieves the products that contain a desc text in a title and
	 * the publicationDate today or before
	 * 
	 * @param desc    the text to search
	 * @param pubDate the date of the publication date
	 * @return collection of sales that contain desc and published before pubDate
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate);

	/**
	 * This method calls the data access to initialize the database with some
	 * sellers and products. It is only invoked when the option "initialize" is
	 * declared in the tag dataBaseOpenMode of resources/config.xml file
	 */
	public void initializeBD();

	public Image downloadImage(String imageName);

	public Seller login(String email, String password);

	public Seller register(String email, String name, String userName, String password);

	public List<Kategoria> getAllKategoriak();

	public List<Sale> getPublishedSales(String desc, Date pubDate, Kategoria kategoria);

}
