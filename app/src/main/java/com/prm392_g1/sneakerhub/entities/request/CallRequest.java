package com.prm392_g1.sneakerhub.entities.request;
import java.util.List;
public class CallRequest {
    private From from;
    private List<To> to;
    private String answer_url;
    private List<Action> actions;

    public CallRequest() {}

    public CallRequest(From from, List<To> to, String answer_url, List<Action> actions) {
        this.from = from;
        this.to = to;
        this.answer_url = answer_url;
        this.actions = actions;
    }

    public From getFrom() {
        return from;
    }

    public void setFrom(From from) {
        this.from = from;
    }

    public List<To> getTo() {
        return to;
    }

    public void setTo(List<To> to) {
        this.to = to;
    }

    public String getAnswer_url() {
        return answer_url;
    }

    public void setAnswer_url(String answer_url) {
        this.answer_url = answer_url;
    }

    public List<Action> getActions() {
        return actions;
    }

    public void setActions(List<Action> actions) {
        this.actions = actions;
    }

    public static class From {
        private String type;
        private String number;
        private String alias;

        public From() {}

        public From(String type, String number, String alias) {
            this.type = type;
            this.number = number;
            this.alias = alias;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public String getAlias() {
            return alias;
        }

        public void setAlias(String alias) {
            this.alias = alias;
        }
    }

    public static class To {
        private String type;
        private String number;
        private String alias;

        public To() {}

        public To(String type, String number, String alias) {
            this.type = type;
            this.number = number;
            this.alias = alias;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public String getAlias() {
            return alias;
        }

        public void setAlias(String alias) {
            this.alias = alias;
        }
    }

    public static class Action {
        private String action;
        private String text;

        public Action() {}

        public Action(String action, String text) {
            this.action = action;
            this.text = text;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}
