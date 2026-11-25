package wacdo.controller;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class ErreurControllerAdvice {
    @ExceptionHandler(wacdo.service.OperationRefuseeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String operationRefusee(wacdo.service.OperationRefuseeException exception, Model model) {
        model.addAttribute("erreur", exception.getMessage());
        return "erreur";
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflit(Model model) {
        model.addAttribute("erreur", "Cette opération est impossible car les données sont utilisées ou ont été modifiées. Revenez à la liste et réessayez.");
        return "erreur";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String validation(Model model) {
        model.addAttribute("erreur", "Les données ne respectent pas les règles de validation. Revenez au formulaire et vérifiez la saisie.");
        return "erreur";
    }
}
