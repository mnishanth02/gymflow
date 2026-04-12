package in.gymflow.modules.member.api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UpdateMemberRequest {

	@Size(max = 255)
	private String fullName;

	@Email
	@Size(max = 320)
	private String email;

	@Size(max = 30)
	private String phoneNumber;

	@JsonIgnore
	private boolean fullNameSet;

	@JsonIgnore
	private boolean emailSet;

	@JsonIgnore
	private boolean phoneNumberSet;

	public String getFullName() {
		return this.fullName;
	}

	@JsonSetter(value = "fullName", nulls = Nulls.SET)
	public void setFullName(String fullName) {
		this.fullName = fullName;
		this.fullNameSet = true;
	}

	public String getEmail() {
		return this.email;
	}

	@JsonSetter(value = "email", nulls = Nulls.SET)
	public void setEmail(String email) {
		this.email = email;
		this.emailSet = true;
	}

	public String getPhoneNumber() {
		return this.phoneNumber;
	}

	@JsonSetter(value = "phoneNumber", nulls = Nulls.SET)
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
		this.phoneNumberSet = true;
	}

	@JsonIgnore
	public boolean isFullNameSet() {
		return this.fullNameSet;
	}

	@JsonIgnore
	public boolean isEmailSet() {
		return this.emailSet;
	}

	@JsonIgnore
	public boolean isPhoneNumberSet() {
		return this.phoneNumberSet;
	}

	@JsonIgnore
	public boolean isEmpty() {
		return !this.fullNameSet && !this.emailSet && !this.phoneNumberSet;
	}

}
