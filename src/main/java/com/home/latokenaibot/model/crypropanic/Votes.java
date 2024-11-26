
package com.home.latokenaibot.model.crypropanic;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.processing.Generated;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "negative",
    "positive",
    "important",
    "liked",
    "disliked",
    "lol",
    "toxic",
    "saved",
    "comments"
})
@Generated("jsonschema2pojo")
public class Votes {

    @JsonProperty("negative")
    private Integer negative;
    @JsonProperty("positive")
    private Integer positive;
    @JsonProperty("important")
    private Integer important;
    @JsonProperty("liked")
    private Integer liked;
    @JsonProperty("disliked")
    private Integer disliked;
    @JsonProperty("lol")
    private Integer lol;
    @JsonProperty("toxic")
    private Integer toxic;
    @JsonProperty("saved")
    private Integer saved;
    @JsonProperty("comments")
    private Integer comments;
    @JsonIgnore
    private Map<String, Object> additionalProperties = new HashMap<String, Object>();

    @JsonProperty("negative")
    public Integer getNegative() {
        return negative;
    }

    @JsonProperty("negative")
    public void setNegative(Integer negative) {
        this.negative = negative;
    }

    public Votes withNegative(Integer negative) {
        this.negative = negative;
        return this;
    }

    @JsonProperty("positive")
    public Integer getPositive() {
        return positive;
    }

    @JsonProperty("positive")
    public void setPositive(Integer positive) {
        this.positive = positive;
    }

    public Votes withPositive(Integer positive) {
        this.positive = positive;
        return this;
    }

    @JsonProperty("important")
    public Integer getImportant() {
        return important;
    }

    @JsonProperty("important")
    public void setImportant(Integer important) {
        this.important = important;
    }

    public Votes withImportant(Integer important) {
        this.important = important;
        return this;
    }

    @JsonProperty("liked")
    public Integer getLiked() {
        return liked;
    }

    @JsonProperty("liked")
    public void setLiked(Integer liked) {
        this.liked = liked;
    }

    public Votes withLiked(Integer liked) {
        this.liked = liked;
        return this;
    }

    @JsonProperty("disliked")
    public Integer getDisliked() {
        return disliked;
    }

    @JsonProperty("disliked")
    public void setDisliked(Integer disliked) {
        this.disliked = disliked;
    }

    public Votes withDisliked(Integer disliked) {
        this.disliked = disliked;
        return this;
    }

    @JsonProperty("lol")
    public Integer getLol() {
        return lol;
    }

    @JsonProperty("lol")
    public void setLol(Integer lol) {
        this.lol = lol;
    }

    public Votes withLol(Integer lol) {
        this.lol = lol;
        return this;
    }

    @JsonProperty("toxic")
    public Integer getToxic() {
        return toxic;
    }

    @JsonProperty("toxic")
    public void setToxic(Integer toxic) {
        this.toxic = toxic;
    }

    public Votes withToxic(Integer toxic) {
        this.toxic = toxic;
        return this;
    }

    @JsonProperty("saved")
    public Integer getSaved() {
        return saved;
    }

    @JsonProperty("saved")
    public void setSaved(Integer saved) {
        this.saved = saved;
    }

    public Votes withSaved(Integer saved) {
        this.saved = saved;
        return this;
    }

    @JsonProperty("comments")
    public Integer getComments() {
        return comments;
    }

    @JsonProperty("comments")
    public void setComments(Integer comments) {
        this.comments = comments;
    }

    public Votes withComments(Integer comments) {
        this.comments = comments;
        return this;
    }

    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
    }

    public Votes withAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(Votes.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
        sb.append("negative");
        sb.append('=');
        sb.append(((this.negative == null)?"<null>":this.negative));
        sb.append(',');
        sb.append("positive");
        sb.append('=');
        sb.append(((this.positive == null)?"<null>":this.positive));
        sb.append(',');
        sb.append("important");
        sb.append('=');
        sb.append(((this.important == null)?"<null>":this.important));
        sb.append(',');
        sb.append("liked");
        sb.append('=');
        sb.append(((this.liked == null)?"<null>":this.liked));
        sb.append(',');
        sb.append("disliked");
        sb.append('=');
        sb.append(((this.disliked == null)?"<null>":this.disliked));
        sb.append(',');
        sb.append("lol");
        sb.append('=');
        sb.append(((this.lol == null)?"<null>":this.lol));
        sb.append(',');
        sb.append("toxic");
        sb.append('=');
        sb.append(((this.toxic == null)?"<null>":this.toxic));
        sb.append(',');
        sb.append("saved");
        sb.append('=');
        sb.append(((this.saved == null)?"<null>":this.saved));
        sb.append(',');
        sb.append("comments");
        sb.append('=');
        sb.append(((this.comments == null)?"<null>":this.comments));
        sb.append(',');
        sb.append("additionalProperties");
        sb.append('=');
        sb.append(((this.additionalProperties == null)?"<null>":this.additionalProperties));
        sb.append(',');
        if (sb.charAt((sb.length()- 1)) == ',') {
            sb.setCharAt((sb.length()- 1), ']');
        } else {
            sb.append(']');
        }
        return sb.toString();
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = ((result* 31)+((this.important == null)? 0 :this.important.hashCode()));
        result = ((result* 31)+((this.toxic == null)? 0 :this.toxic.hashCode()));
        result = ((result* 31)+((this.negative == null)? 0 :this.negative.hashCode()));
        result = ((result* 31)+((this.comments == null)? 0 :this.comments.hashCode()));
        result = ((result* 31)+((this.saved == null)? 0 :this.saved.hashCode()));
        result = ((result* 31)+((this.lol == null)? 0 :this.lol.hashCode()));
        result = ((result* 31)+((this.positive == null)? 0 :this.positive.hashCode()));
        result = ((result* 31)+((this.disliked == null)? 0 :this.disliked.hashCode()));
        result = ((result* 31)+((this.additionalProperties == null)? 0 :this.additionalProperties.hashCode()));
        result = ((result* 31)+((this.liked == null)? 0 :this.liked.hashCode()));
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof Votes) == false) {
            return false;
        }
        Votes rhs = ((Votes) other);
        return (((((((((((this.important == rhs.important)||((this.important!= null)&&this.important.equals(rhs.important)))&&((this.toxic == rhs.toxic)||((this.toxic!= null)&&this.toxic.equals(rhs.toxic))))&&((this.negative == rhs.negative)||((this.negative!= null)&&this.negative.equals(rhs.negative))))&&((this.comments == rhs.comments)||((this.comments!= null)&&this.comments.equals(rhs.comments))))&&((this.saved == rhs.saved)||((this.saved!= null)&&this.saved.equals(rhs.saved))))&&((this.lol == rhs.lol)||((this.lol!= null)&&this.lol.equals(rhs.lol))))&&((this.positive == rhs.positive)||((this.positive!= null)&&this.positive.equals(rhs.positive))))&&((this.disliked == rhs.disliked)||((this.disliked!= null)&&this.disliked.equals(rhs.disliked))))&&((this.additionalProperties == rhs.additionalProperties)||((this.additionalProperties!= null)&&this.additionalProperties.equals(rhs.additionalProperties))))&&((this.liked == rhs.liked)||((this.liked!= null)&&this.liked.equals(rhs.liked))));
    }

}
