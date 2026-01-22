package com.Thusia.RestAPI.Entitys;

import java.util.Arrays;

public class CrmAttributeAccountReceive implements CrmAttributeInterface {
    public String name;
    private String date_entered;
    private String date_modified;
    private String modified_user_id;
    private String modified_by_name;
    private String created_by;
    private String created_by_name;
    private String description;
    private String deleted;
    private String created_by_link;
    private String modified_user_link;
    private String assigned_user_id;
    private String assigned_user_name;
    private String assigned_user_link;
    private String SecurityGroups;

    public String industry;
    private String annual_revenue;
    private String phone_fax;
    private String billing_address_street;
    private String billing_address_street_2;
    private String billing_address_street_3;
    private String billing_address_street_4;
    private String billing_address_city;
    private String billing_address_state;
    private String billing_address_postalcode;
    private String billing_address_country;
    private String rating;
    private String phone_office;
    private String phone_alternate;
    private String website;
    private String ownership;
    private String employees;
    private String ticker_symbol;
    private String shipping_address_street;
    private String shipping_address_street_2;
    private String shipping_address_street_3;
    private String shipping_address_street_4;
    private String shipping_address_city;
    private String shipping_address_state;
    private String shipping_address_postalcode;
    private String shipping_address_country;
    public String email1;
    public String email_addresses_primary;
    public String email_addresses;
    public String email_addresses_non_primary;
    public String parent_id;
    public String sic_code;
    public String parent_name;
    public String members;
    public Object member_of;
    public String email_opt_out;
    public String invalid_email;
    public String cases;
    public String email;
    public String tasks;
    public String notes;
    public String meetings;
    public String calls;
    public String emails;
    public String documents;
    public String bugs;
    public String contacts;
    public String opportunities;
    public String project;
    public String leads;
    public String campaigns;
    public Object campaign_accounts;
    public String campaign_id;
    public String campaign_name;
    public String prospect_lists;
    public String aos_quotes;
    public String aos_invoices;
    public String aos_contracts;
    public String jjwg_maps_lat_c;
    public String jjwg_maps_geocode_status_c;
    public String jjwg_maps_address_c;
    public String jjwg_maps_lng_c;


    public String toString() {
        return "{name: " + this.name + ", deleted: " + this.deleted + ", email1: " + this.email1 + ", campaign_accounts: " + this.campaign_accounts+ ", rating: " + this.rating  + ", Note, there are other attributes but are not printed}";
    }

    //This method is used to read the emails that are already made for the user.
    // We store the emails in the property "ownership" of the account. This is a default property and will not require
    // updating the attributes of account in SuiteCRM.
    public String[] getCurrentEmails() {
        String[] maskEmails;

        if (this.ownership == null || this.ownership.isEmpty()) {
            rating = "0";
            maskEmails = new String[0];
            System.out.println("it was empty. L97@CrmAccountAttribute. We return: " + Arrays.toString(maskEmails));
        } else {
            maskEmails = this.ownership.split(";");
            System.out.println("it was NOT empty. line 100 of CrmAccountAttribute.java");
        }

        if ( !(String.valueOf(maskEmails.length)).equals(this.rating)) {
            System.out.println("rating = " + this.rating);

            throw new RuntimeException("Ownership of the account is empty but account rating which shows number of emails is equal to 0");
        }
        return maskEmails;
    }
}
