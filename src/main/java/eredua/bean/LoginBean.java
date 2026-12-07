package eredua.bean;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String name;
	private String userName;
	private String email;
	private String password;
	private Seller currentUser;

	private BLFacade facadeBL;

	public LoginBean() {
		this.facadeBL = FacadeBean.getBusinessLogic();
	}

	public String login() {
		Seller seller = facadeBL.login(email, password);
		if (seller != null) {
			this.currentUser = seller;
			this.password = null;
			return "Main";
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Emaila edo pasahitza okerra da.", null));
			return null;
		}
	}

	public String logout() {
		this.currentUser = null;
		this.email = null;
		this.password = null;
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "Main2";
	}

	public boolean isLoggedIn() {
		return currentUser != null;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Seller getCurrentUser() {
		return currentUser;
	}

	public void setCurrentUser(Seller currentUser) {
		this.currentUser = currentUser;
	}

	public String register() {
		Seller seller = facadeBL.register(email, name, userName, password);
		if (seller != null) {
			this.currentUser = seller;
			this.password = null;
			return "Main";
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email hori jada erregistratuta dago!", null));
			return null;
		}
	}
}