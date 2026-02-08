package com.example.productstockservice.soap.wsdl;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

@XmlRootElement(name = "UpdateStockRequest", namespace = "http://example.com/product/stock")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class UpdateStockRequest {

    @XmlElement(required = true)
    private Long productId;

    @XmlElement(required = true)
    private Integer quantity;
}
