package com.avazzy.devPortal.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "ApiImport")
public record ApiImportDto(
        @JacksonXmlProperty(localName = "system") String system,
        @JacksonXmlProperty(localName = "interface") String interfaceName,
        @JacksonXmlProperty(localName = "url") String url,
        @JacksonXmlProperty(localName = "daysToExpire") int daysToExpire
) {}

