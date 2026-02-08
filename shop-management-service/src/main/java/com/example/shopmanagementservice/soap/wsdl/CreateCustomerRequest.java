package com.example.shopmanagementservice.soap.wsdl;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

@XmlRootElement(name = "CreateCustomerRequest", namespace = "http://example.com/shop/customer")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class CreateCustomerRequest {

    @XmlElement(required = true)
    private String name;

    @XmlElement(required = true)
    private String email;
}
