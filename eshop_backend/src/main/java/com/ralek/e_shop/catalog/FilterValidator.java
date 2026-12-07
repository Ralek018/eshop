package com.ralek.e_shop.catalog;

import com.ralek.e_shop.catalog.product.SpecificationDefinition;
import com.ralek.e_shop.catalog.product.SpecificationKind;
import com.ralek.e_shop.catalog.product.SpecificationProperties;
import com.ralek.e_shop.exceptions.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FilterValidator {

    private final SpecificationProperties specificationsProperties;

    public FilterValidator(SpecificationProperties specificationsProperties) {
        this.specificationsProperties = specificationsProperties;
    }

    private Map<SpecificationType, List<SpecificationDefinition>> getFilterMap(){

        return specificationsProperties.filters();
    }

    private Map<String,SpecificationDefinition> getFiltersForType(SpecificationType type){

        var list = getFilterMap().get(type);
        if(list == null) throw new InvalidRequestException("Category has no filters for [" + type + "]");
        return list.stream()
                .collect(Collectors.toMap(SpecificationDefinition::key,sd->sd));
    }

    public void validateTypeOrThrow(SpecificationType type){

        if(!getFilterMap().containsKey(type)){
            throw new InvalidRequestException("No such category type: %s exists"
                    .formatted(type.name()));
        }
    }

    public void validateOrThrow (SpecificationType type, Map<String,Object> requestFilters){

        var filterMap = getFiltersForType(type);
        for(String s: requestFilters.keySet()){

            if(!filterMap.containsKey(s)) throw new InvalidRequestException("No such filter [" + s + "] exists");
            var requestKind = requestFilters.get(s);
            var filterKind = filterMap.get(s).kind();

            boolean matches = switch (filterKind){
                case NUMBER -> requestKind instanceof Number;
                case TEXT -> requestKind instanceof String s1 && !s1.isBlank();
                case BOOLEAN -> requestKind instanceof Boolean;
            };

            if(!matches) throw new InvalidRequestException(("Kind mismatch for filter [%s] " +
                    "-> expected %s but received %s").formatted(s,filterKind,requestKind));
        }
    }
}
