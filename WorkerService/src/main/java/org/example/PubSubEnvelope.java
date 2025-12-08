package org.example;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
public class PubSubEnvelope {

    @JsonProperty("name")
    public String name;

    @JsonProperty("msg")
    public String msg;
}
